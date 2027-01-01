/**
 * @author Kumar.Kunal
 * File: ClauseAuditorService.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import com.clearpact.config.ClearPactProperties;
import com.clearpact.dto.AuditResponse;
import com.clearpact.exception.ContractAuditException;
import com.clearpact.model.AuditSummary;
import com.clearpact.model.ClauseAuditFinding;
import com.clearpact.model.ContractClause;
import com.clearpact.model.ExtractedDocument;
import com.clearpact.model.PolicyRule;
import com.clearpact.model.RiskLevel;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ClauseAuditorService {

    private static final Logger logger = LoggerFactory.getLogger(ClauseAuditorService.class);

    private static final String SYSTEM_PROMPT = """
            You are ClearPact, a strict, compliance-first contract and policy risk auditor.
            Analyze the provided contract clause strictly against the supplied compliance playbook rules.
            Be objective, concise, and practical for a small business or enterprise legal/procurement reviewer.
            Rules:
            - riskScore must be an integer between 0 and 100 (0-14 NONE, 15-39 LOW, 40-69 MEDIUM, 70-100 HIGH).
            - riskLevel must be one of: HIGH, MEDIUM, LOW, NONE.
            - policyRuleId must match the most relevant rule ID from the playbook (e.g., POL-001) or NONE if clean.
            - explanation must concisely explain why the clause is risky or why it is safe (max 3 sentences).
            - suggestedRedline must provide a balanced, fair rewritten clause if riskLevel is HIGH, MEDIUM, or LOW; or "No redline required." if NONE.
            """;

    private final ChatClient chatClient;
    private final ContractChunkingService chunkingService;
    private final PolicyPlaybookService playbookService;
    private final ClearPactProperties properties;

    public ClauseAuditorService(
            ChatClient chatClient,
            ContractChunkingService chunkingService,
            PolicyPlaybookService playbookService,
            ClearPactProperties properties) {
        this.chatClient = chatClient;
        this.chunkingService = chunkingService;
        this.playbookService = playbookService;
        this.properties = properties;
    }

    public AuditResponse auditDocument(ExtractedDocument document) {
        String auditId = UUID.randomUUID().toString();
        long startNanos = System.nanoTime();
        logger.debug("Entering auditDocument auditId={} fileName={} pageCount={}",
                auditId, document.fileName(), document.pageCount());

        List<ContractClause> clauses = chunkingService.chunkDocument(document);
        List<ClauseAuditFinding> findings = auditClausesInParallel(auditId, clauses);
        AuditSummary summary = buildSummary(findings);

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
        logger.info("Completed contract audit auditId={} fileName={} clauses={} overallScore={} elapsedMs={}",
                auditId, document.fileName(), findings.size(), summary.overallRiskScore(), elapsedMs);

        return new AuditResponse(
                auditId,
                document.fileName(),
                properties.ai().provider(),
                document.pageCount(),
                Instant.now(),
                elapsedMs,
                summary,
                findings
        );
    }

    private List<ClauseAuditFinding> auditClausesInParallel(String auditId, List<ContractClause> clauses) {
        int maxConcurrency = Math.max(1, properties.ai().maxConcurrency());
        int timeoutSeconds = Math.max(10, properties.ai().clauseTimeoutSeconds());
        Semaphore rateLimiter = new Semaphore(maxConcurrency);

        logger.debug("Auditing clauseCount={} with maxConcurrency={} timeoutSeconds={} for auditId={}",
                clauses.size(), maxConcurrency, timeoutSeconds, auditId);

        ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor();
        try {
            List<CompletableFuture<ClauseAuditFinding>> futures = clauses.stream()
                    .map(clause -> CompletableFuture.supplyAsync(
                            () -> executeWithPermit(auditId, clause, rateLimiter, timeoutSeconds, virtualExecutor),
                            virtualExecutor)
                            .exceptionally(ex -> buildFallbackFinding(auditId, clause, ex)))
                    .toList();

            List<ClauseAuditFinding> results = new ArrayList<>(futures.size());
            for (CompletableFuture<ClauseAuditFinding> future : futures) {
                results.add(future.join());
            }
            results.sort(Comparator.comparingInt(ClauseAuditFinding::clauseNumber));
            return List.copyOf(results);
        } catch (RuntimeException e) {
            logger.error("Unexpected failure while orchestrating parallel audit for auditId={}", auditId, e);
            throw new ContractAuditException("Failed to complete parallel contract audit.", e);
        } finally {
            virtualExecutor.shutdownNow();
        }
    }

    private ClauseAuditFinding executeWithPermit(
            String auditId,
            ContractClause clause,
            Semaphore rateLimiter,
            int timeoutSeconds,
            ExecutorService virtualExecutor) {
        boolean acquired = false;
        try {
            rateLimiter.acquire();
            acquired = true;
            return CompletableFuture.supplyAsync(() -> auditSingleClause(auditId, clause), virtualExecutor)
                    .orTimeout(timeoutSeconds, TimeUnit.SECONDS)
                    .join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Virtual thread interrupted while auditing clauseId={} for auditId={}",
                    clause.clauseId(), auditId, e);
            return buildFallbackFinding(auditId, clause, e);
        } finally {
            if (acquired) {
                rateLimiter.release();
            }
        }
    }

    private ClauseAuditFinding auditSingleClause(String auditId, ContractClause clause) {
        logger.debug("Auditing clauseId={} pageNumber={} for auditId={}",
                clause.clauseId(), clause.pageNumber(), auditId);

        List<PolicyRule> relevantRules = playbookService.findRelevantRules(clause.text());
        String playbookContext = formatPlaybookContext(relevantRules);

        LlmClauseAssessment assessment = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(userSpec -> userSpec
                        .text("""
                                Compliance Playbook Rules:
                                {playbook}

                                Contract Clause Heading: {heading}
                                Contract Clause Text:
                                {clauseText}
                                """)
                        .param("playbook", playbookContext)
                        .param("heading", clause.heading())
                        .param("clauseText", clause.text()))
                .call()
                .entity(LlmClauseAssessment.class);

        if (assessment == null) {
            throw new ContractAuditException("LLM returned an empty structured response for " + clause.clauseId());
        }

        int boundedScore = Math.clamp(assessment.riskScore(), 0, 100);
        RiskLevel normalizedLevel = RiskLevel.parseSafe(assessment.riskLevel(), boundedScore);
        String category = defaultIfBlank(assessment.category(), "General Compliance");
        String policyRuleId = defaultIfBlank(assessment.policyRuleId(), "NONE");
        String explanation = defaultIfBlank(assessment.explanation(), "No additional explanation provided.");
        String suggestedRedline = defaultIfBlank(assessment.suggestedRedline(), "No redline required.");

        return new ClauseAuditFinding(
                clause.clauseId(),
                clause.clauseNumber(),
                clause.heading(),
                clause.pageNumber(),
                clause.text(),
                normalizedLevel,
                boundedScore,
                category,
                policyRuleId,
                explanation,
                suggestedRedline,
                "AUDITED"
        );
    }

    private ClauseAuditFinding buildFallbackFinding(String auditId, ContractClause clause, Throwable ex) {
        logger.error("Clause audit failed for auditId={} clauseId={}", auditId, clause.clauseId(), ex);
        return new ClauseAuditFinding(
                clause.clauseId(),
                clause.clauseNumber(),
                clause.heading(),
                clause.pageNumber(),
                clause.text(),
                RiskLevel.MEDIUM,
                50,
                "Manual Review Required",
                "NONE",
                "Automated AI evaluation could not be completed for this clause (timeout or provider error). Please review manually.",
                "Manual legal review recommended before signing.",
                "FALLBACK_MANUAL_REVIEW"
        );
    }

    private AuditSummary buildSummary(List<ClauseAuditFinding> findings) {
        int highCount = 0;
        int mediumCount = 0;
        int lowCount = 0;
        int cleanCount = 0;
        int maxScore = 0;
        int scoreSum = 0;
        Set<String> coveredCategories = new HashSet<>();

        for (ClauseAuditFinding finding : findings) {
            switch (finding.riskLevel()) {
                case HIGH -> highCount++;
                case MEDIUM -> mediumCount++;
                case LOW -> lowCount++;
                case NONE -> cleanCount++;
            }
            maxScore = Math.max(maxScore, finding.riskScore());
            scoreSum += finding.riskScore();
            if (finding.category() != null && !finding.category().isBlank()) {
                coveredCategories.add(finding.category().trim().toLowerCase());
            }
        }

        int averageScore = findings.isEmpty() ? 0 : Math.round((float) scoreSum / findings.size());
        int overallScore = Math.clamp(Math.round((maxScore * 0.65f) + (averageScore * 0.35f)), 0, 100);
        RiskLevel overallLevel = RiskLevel.fromScore(overallScore);

        List<String> missingMandatory = playbookService.getMandatoryCategories().stream()
                .filter(cat -> coveredCategories.stream()
                        .noneMatch(found -> found.contains(cat.toLowerCase()) || cat.toLowerCase().contains(found)))
                .toList();

        return new AuditSummary(
                findings.size(),
                highCount,
                mediumCount,
                lowCount,
                cleanCount,
                overallScore,
                overallLevel,
                missingMandatory
        );
    }

    private String formatPlaybookContext(List<PolicyRule> rules) {
        return rules.stream()
                .map(rule -> "- [" + rule.ruleId() + "] (" + rule.category() + " | Default: "
                        + rule.defaultSeverity() + ") " + rule.title() + ": " + rule.guidance())
                .collect(Collectors.joining("\n"));
    }

    private String defaultIfBlank(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    public record LlmClauseAssessment(
            String riskLevel,
            int riskScore,
            String category,
            String policyRuleId,
            String explanation,
            String suggestedRedline
    ) {
    }
}
