/**
 * @author Kumar.Kunal
 * File: PdfExtractionException.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.exception;

public class PdfExtractionException extends RuntimeException {

    public PdfExtractionException(String message) {
        super(message);
    }

    public PdfExtractionException(String message, Throwable cause) {
        super(message, cause);
    }
}
