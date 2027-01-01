/**
 * @author Kumar.Kunal
 * File: ExtractedDocument.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.model;

import java.util.List;

public record ExtractedDocument(
        String fileName,
        int pageCount,
        String fullText,
        List<String> pageTexts
) {
}
