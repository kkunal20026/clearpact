/**
 * @author Kumar.Kunal
 * File: AuditSummary.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.model;

import java.util.List;

public record AuditSummary(
        int totalClauses,
        int highRiskCount,
        int mediumRiskCount,
        int lowRiskCount,
        int cleanCount,
        int overallRiskScore,
        RiskLevel overallRiskLevel,
        List<String> missingMandatoryCategories
) {
}
