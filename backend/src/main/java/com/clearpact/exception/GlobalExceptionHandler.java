/**
 * @author Kumar.Kunal
 * File: GlobalExceptionHandler.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.exception;

import com.clearpact.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidContractException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidContract(
            InvalidContractException ex,
            HttpServletRequest request) {
        logger.error("Invalid contract input on path={}", request.getRequestURI(), ex);
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        logger.error("Request validation failed on path={} errorCount={}",
                request.getRequestURI(), details.size(), ex);
        return buildError(HttpStatus.BAD_REQUEST, "Validation failed for request payload.", request.getRequestURI(), details);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleMaxUploadSize(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request) {
        logger.error("Uploaded file exceeded size limit on path={}", request.getRequestURI(), ex);
        return buildError(HttpStatus.CONTENT_TOO_LARGE,
                "Uploaded PDF exceeds the 10 MB maximum file size limit.",
                request.getRequestURI(),
                List.of());
    }

    @ExceptionHandler(PdfExtractionException.class)
    public ResponseEntity<ApiErrorResponse> handlePdfExtraction(
            PdfExtractionException ex,
            HttpServletRequest request) {
        logger.error("PDF text extraction failed on path={}", request.getRequestURI(), ex);
        return buildError(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage(), request.getRequestURI(), List.of());
    }

    @ExceptionHandler(ContractAuditException.class)
    public ResponseEntity<ApiErrorResponse> handleContractAudit(
            ContractAuditException ex,
            HttpServletRequest request) {
        logger.error("Contract AI audit execution failed on path={}", request.getRequestURI(), ex);
        return buildError(HttpStatus.BAD_GATEWAY, ex.getMessage(), request.getRequestURI(), List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(
            Exception ex,
            HttpServletRequest request) {
        logger.error("Unhandled server exception on path={}", request.getRequestURI(), ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred while processing the contract audit.",
                request.getRequestURI(),
                List.of());
    }

    private ResponseEntity<ApiErrorResponse> buildError(
            HttpStatus status,
            String message,
            String path,
            List<String> details) {
        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                details
        );
        return ResponseEntity.status(status).body(body);
    }
}
