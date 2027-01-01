/**
 * @author Kumar.Kunal
 * File: ClauseAuditFinding.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.model;

public record ClauseAuditFinding(
        String clauseId,
        int clauseNumber,
        String heading,
        int pageNumber,
        String originalText,
        RiskLevel riskLevel,
        int riskScore,
        String category,
        String policyRuleId,
        String explanation,
        String suggestedRedline,
        String auditStatus
) {
}
