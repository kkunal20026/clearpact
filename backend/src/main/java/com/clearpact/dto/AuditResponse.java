/**
 * @author Kumar.Kunal
 * File: AuditResponse.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.dto;

import com.clearpact.model.AuditSummary;
import com.clearpact.model.ClauseAuditFinding;
import java.time.Instant;
import java.util.List;

public record AuditResponse(
        String auditId,
        String documentName,
        String provider,
        int pageCount,
        Instant auditedAt,
        long processingTimeMs,
        AuditSummary summary,
        List<ClauseAuditFinding> findings
) {
}
