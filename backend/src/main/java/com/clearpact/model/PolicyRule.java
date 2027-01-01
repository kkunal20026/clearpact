/**
 * @author Kumar.Kunal
 * File: PolicyRule.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.model;

import java.util.List;

public record PolicyRule(
        String ruleId,
        String category,
        String title,
        String guidance,
        RiskLevel defaultSeverity,
        List<String> keywords
) {
}
