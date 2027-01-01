/**
 * @author Kumar.Kunal
 * File: AuditRequestText.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuditRequestText(
        @NotBlank(message = "Contract name is required")
        @Size(max = 200, message = "Contract name must not exceed 200 characters")
        String contractName,

        @NotBlank(message = "Contract text is required")
        @Size(min = 50, max = 150000, message = "Contract text must be between 50 and 150000 characters")
        String contractText
) {
}
