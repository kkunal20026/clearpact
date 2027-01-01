/**
 * @author Kumar.Kunal
 * File: ClauseAuditorServiceTest.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.clearpact.config.ClearPactProperties;
import com.clearpact.dto.AuditResponse;
import com.clearpact.model.ExtractedDocument;
import com.clearpact.model.RiskLevel;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.ai.chat.client.ChatClient;

class ClauseAuditorServiceTest {

    private ChatClient chatClient;
    private ClauseAuditorService auditorService;
    private ContractChunkingService chunkingService;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class, Answers.RETURNS_DEEP_STUBS);
        ClearPactProperties properties = new ClearPactProperties(
                new ClearPactProperties.AiProperties("ollama", 2, 30),
                new ClearPactProperties.ChunkingProperties(1500, 40, 20),
                new ClearPactProperties.CorsProperties("http://localhost:5173")
        );
        chunkingService = new ContractChunkingService(properties);
        PolicyPlaybookService playbookService = new PolicyPlaybookService();
        auditorService = new ClauseAuditorService(chatClient, chunkingService, playbookService, properties);
    }

    @Test
    @SuppressWarnings("unchecked")
    void auditDocumentReturnsStructuredFindingsAndSummary() {
        ClauseAuditorService.LlmClauseAssessment highRiskAssessment =
                new ClauseAuditorService.LlmClauseAssessment(
                        "HIGH",
                        88,
                        "Auto-Renewal",
                        "POL-001",
                        "Automatically locks customer into a 24-month renewal with a 90-day notice window.",
                        "This Agreement renews only upon mutual written consent at least 30 days before expiration."
                );

        when(chatClient.prompt()
                .system(anyString())
                .user(any(Consumer.class))
                .call()
                .entity(ClauseAuditorService.LlmClauseAssessment.class))
                .thenReturn(highRiskAssessment);

        ExtractedDocument doc = chunkingService.fromPlainText(
                "vendor-msa.pdf",
                """
                1. Term and Automatic Renewal
                This Agreement automatically renews for 24 months unless Customer sends written notice 90 days before expiration.
                """
        );

        AuditResponse response = auditorService.auditDocument(doc);

        assertThat(response.documentName()).isEqualTo("vendor-msa.pdf");
        assertThat(response.findings()).hasSize(1);
        assertThat(response.findings().get(0).riskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(response.findings().get(0).policyRuleId()).isEqualTo("POL-001");
        assertThat(response.summary().highRiskCount()).isEqualTo(1);
        assertThat(response.summary().overallRiskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(response.summary().missingMandatoryCategories())
                .contains("Liability Cap", "Termination", "Data Privacy & Security");
    }

    @Test
    @SuppressWarnings("unchecked")
    void auditDocumentFallsBackGracefullyWhenLlmThrows() {
        when(chatClient.prompt()
                .system(anyString())
                .user(any(Consumer.class))
                .call()
                .entity(ClauseAuditorService.LlmClauseAssessment.class))
                .thenThrow(new RuntimeException("Simulated provider timeout"));

        ExtractedDocument doc = chunkingService.fromPlainText(
                "lease.pdf",
                """
                1. Base Rent Escalation
                Landlord may adjust monthly rent at its sole discretion every six months without any cap.
                """
        );

        AuditResponse response = auditorService.auditDocument(doc);

        assertThat(response.findings()).hasSize(1);
        assertThat(response.findings().get(0).auditStatus()).isEqualTo("FALLBACK_MANUAL_REVIEW");
        assertThat(response.findings().get(0).riskLevel()).isEqualTo(RiskLevel.MEDIUM);
    }
}
