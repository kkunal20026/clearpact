/**
 * @author Kumar.Kunal
 * File: RiskLevel.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.model;

public enum RiskLevel {
    HIGH,
    MEDIUM,
    LOW,
    NONE;

    public static RiskLevel fromScore(int score) {
        if (score >= 70) {
            return HIGH;
        }
        if (score >= 40) {
            return MEDIUM;
        }
        if (score >= 15) {
            return LOW;
        }
        return NONE;
    }

    public static RiskLevel parseSafe(String rawLevel, int fallbackScore) {
        if (rawLevel == null || rawLevel.isBlank()) {
            return fromScore(fallbackScore);
        }
        return switch (rawLevel.trim().toUpperCase()) {
            case "HIGH", "CRITICAL" -> HIGH;
            case "MEDIUM", "MODERATE" -> MEDIUM;
            case "LOW" -> LOW;
            case "NONE", "SAFE", "CLEAN" -> NONE;
            default -> fromScore(fallbackScore);
        };
    }
}
