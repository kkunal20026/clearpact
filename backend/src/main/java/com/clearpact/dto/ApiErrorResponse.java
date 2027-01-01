/**
 * @author Kumar.Kunal
 * File: ApiErrorResponse.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.dto;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
}
