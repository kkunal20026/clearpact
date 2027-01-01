/**
 * @author Kumar.Kunal
 * File: ClearPactProperties.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clearpact")
public record ClearPactProperties(
        AiProperties ai,
        ChunkingProperties chunking,
        CorsProperties cors
) {

    public record AiProperties(
            String provider,
            int maxConcurrency,
            int clauseTimeoutSeconds
    ) {
    }

    public record ChunkingProperties(
            int maxClauseChars,
            int minClauseChars,
            int maxClausesPerContract
    ) {
    }

    public record CorsProperties(
            String allowedOrigins
    ) {
    }
}
