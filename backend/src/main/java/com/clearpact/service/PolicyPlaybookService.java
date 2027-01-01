/**
 * @author Kumar.Kunal
 * File: PolicyPlaybookService.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import com.clearpact.model.PolicyRule;
import com.clearpact.model.RiskLevel;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PolicyPlaybookService {

    private static final Logger logger = LoggerFactory.getLogger(PolicyPlaybookService.class);

    private static final List<PolicyRule> PLAYBOOK_RULES = List.of(
            new PolicyRule(
                    "POL-001",
                    "Auto-Renewal",
                    "Evergreen Auto-Renewal & Narrow Cancellation Window",
                    "Flag automatic renewal clauses that lock the customer into multi-month or annual terms without advance written reminders or with onerous notice windows (>30 days).",
                    RiskLevel.HIGH,
                    List.of("auto-renew", "automatically renew", "evergreen", "renewal term", "notice prior to renewal")
            ),
            new PolicyRule(
                    "POL-002",
                    "Liability Cap",
                    "Unlimited or Asymmetric Liability Exposure",
                    "Flag clauses that impose unlimited liability on the customer, exclude vendor liability entirely, or cap vendor liability below 12 months of fees paid.",
                    RiskLevel.HIGH,
                    List.of("unlimited liability", "limitation of liability", "consequential damages", "indirect damages", "in no event shall", "aggregate liability")
            ),
            new PolicyRule(
                    "POL-003",
                    "Pricing & Fees",
                    "Unilateral Price Increases Without Cap",
                    "Flag clauses permitting the vendor or landlord to raise fees/rent at sole discretion without a percentage cap (e.g., CPI or <=5%) and advance written notice.",
                    RiskLevel.HIGH,
                    List.of("price increase", "increase fees", "sole discretion", "adjust pricing", "rent escalation", "modify fees")
            ),
            new PolicyRule(
                    "POL-004",
                    "Indemnification",
                    "One-Sided or Broad Indemnification",
                    "Flag one-sided indemnification requiring the customer to indemnify the vendor for claims outside the customer's direct control or negligence.",
                    RiskLevel.HIGH,
                    List.of("indemnify", "hold harmless", "defend and indemnify", "indemnification")
            ),
            new PolicyRule(
                    "POL-005",
                    "Intellectual Property",
                    "IP Ownership & Work-for-Hire Overreach",
                    "Flag clauses granting the counterparty ownership of pre-existing IP, customer data, or broad perpetual licenses beyond what is required to deliver the service.",
                    RiskLevel.MEDIUM,
                    List.of("intellectual property", "work made for hire", "perpetual license", "irrevocable license", "feedback", "ownership of")
            ),
            new PolicyRule(
                    "POL-006",
                    "Termination",
                    "Asymmetric Termination & Penalty Fees",
                    "Flag clauses allowing vendor termination for convenience without notice/refund while locking the customer in or imposing early termination penalties.",
                    RiskLevel.HIGH,
                    List.of("terminate", "termination for convenience", "early termination", "suspension", "without refund")
            ),
            new PolicyRule(
                    "POL-007",
                    "Data Privacy & Security",
                    "Weak Data Protection, Breach Notice, or AI Training Rights",
                    "Flag clauses lacking breach notification timelines (<=72 hours), allowing resale/training on customer data, or omitting deletion/return upon termination.",
                    RiskLevel.HIGH,
                    List.of("personal data", "confidential", "data breach", "subprocessor", "privacy", "train", "security")
            ),
            new PolicyRule(
                    "POL-008",
                    "Exclusivity & Non-Compete",
                    "Restrictive Exclusivity or Non-Solicitation",
                    "Flag broad exclusivity, non-compete, or non-solicitation obligations that restrict normal business operations.",
                    RiskLevel.MEDIUM,
                    List.of("non-compete", "exclusivity", "exclusive", "non-solicitation", "restrictive covenant")
            ),
            new PolicyRule(
                    "POL-009",
                    "Dispute Resolution",
                    "Unfavorable Governing Law, Venue, or Mandatory Arbitration",
                    "Flag distant foreign venues, mandatory binding arbitration waiving jury/court rights, or one-sided attorney fee shifting.",
                    RiskLevel.MEDIUM,
                    List.of("governing law", "jurisdiction", "arbitration", "venue", "attorneys' fees", "class action")
            ),
            new PolicyRule(
                    "POL-010",
                    "Payment Terms",
                    "Punitive Late Fees or Immediate Acceleration",
                    "Flag unusually short payment windows (<15 days), excessive late interest (>1.5% per month), or full contract acceleration on minor payment delays.",
                    RiskLevel.LOW,
                    List.of("payment", "invoice", "late fee", "interest", "overdue", "accelerate")
            )
    );

    private static final List<String> MANDATORY_CATEGORIES = List.of(
            "Liability Cap",
            "Termination",
            "Data Privacy & Security"
    );

    public List<PolicyRule> getAllRules() {
        logger.debug("Entering getAllRules ruleCount={}", PLAYBOOK_RULES.size());
        return PLAYBOOK_RULES;
    }

    public List<PolicyRule> findRelevantRules(String clauseText) {
        logger.debug("Entering findRelevantRules clauseLength={}", clauseText != null ? clauseText.length() : 0);
        if (clauseText == null || clauseText.isBlank()) {
            return PLAYBOOK_RULES.subList(0, 3);
        }

        String lower = clauseText.toLowerCase(Locale.ROOT);
        List<PolicyRule> matched = PLAYBOOK_RULES.stream()
                .filter(rule -> rule.keywords().stream().anyMatch(lower::contains))
                .limit(4)
                .toList();

        return matched.isEmpty() ? PLAYBOOK_RULES.subList(0, 4) : matched;
    }

    public List<String> getMandatoryCategories() {
        logger.debug("Entering getMandatoryCategories count={}", MANDATORY_CATEGORIES.size());
        return MANDATORY_CATEGORIES;
    }
}
