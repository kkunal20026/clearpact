/**
 * @author Kumar.Kunal
 * File: PdfTextExtractionService.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import com.clearpact.exception.InvalidContractException;
import com.clearpact.exception.PdfExtractionException;
import com.clearpact.model.ExtractedDocument;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfTextExtractionService {

    private static final Logger logger = LoggerFactory.getLogger(PdfTextExtractionService.class);
    private static final long MAX_FILE_BYTES = 10L * 1024L * 1024L;

    public ExtractedDocument extractText(MultipartFile file) {
        String fileName = file != null && file.getOriginalFilename() != null
                ? file.getOriginalFilename()
                : "unnamed.pdf";
        long fileSize = file != null ? file.getSize() : 0L;
        logger.debug("Entering extractText for fileName={} sizeBytes={}", fileName, fileSize);

        validatePdfFile(file, fileName, fileSize);

        try {
            byte[] pdfBytes = file.getBytes();
            return extractFromBytes(fileName, pdfBytes);
        } catch (IOException e) {
            logger.error("Failed to read uploaded PDF bytes for fileName={}", fileName, e);
            throw new PdfExtractionException("Unable to read uploaded PDF file: " + fileName, e);
        }
    }

    public ExtractedDocument extractFromBytes(String fileName, byte[] pdfBytes) {
        int byteLength = pdfBytes != null ? pdfBytes.length : 0;
        logger.debug("Entering extractFromBytes for fileName={} byteLength={}", fileName, byteLength);

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new InvalidContractException("Uploaded PDF file is empty.");
        }

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            if (document.isEncrypted()) {
                throw new InvalidContractException("Encrypted or password-protected PDF files are not supported.");
            }

            int pageCount = document.getNumberOfPages();
            if (pageCount == 0) {
                throw new InvalidContractException("Uploaded PDF contains no pages.");
            }

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);

            List<String> pageTexts = new ArrayList<>(pageCount);
            StringBuilder fullTextBuilder = new StringBuilder();

            for (int page = 1; page <= pageCount; page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String pageText = normalizeWhitespace(stripper.getText(document));
                pageTexts.add(pageText);
                if (!pageText.isBlank()) {
                    if (!fullTextBuilder.isEmpty()) {
                        fullTextBuilder.append("\n\n");
                    }
                    fullTextBuilder.append(pageText);
                }
            }

            String fullText = fullTextBuilder.toString().trim();
            if (fullText.isBlank()) {
                throw new InvalidContractException(
                        "No selectable text could be extracted from the PDF. Scanned image-only PDFs are not supported in Version 1.");
            }

            logger.info("Extracted text from PDF fileName={} pageCount={} totalChars={}",
                    fileName, pageCount, fullText.length());
            return new ExtractedDocument(fileName, pageCount, fullText, List.copyOf(pageTexts));
        } catch (InvalidContractException e) {
            throw e;
        } catch (IOException e) {
            logger.error("Apache PDFBox failed to parse PDF fileName={}", fileName, e);
            throw new PdfExtractionException("Failed to parse PDF document: " + fileName, e);
        }
    }

    private void validatePdfFile(MultipartFile file, String fileName, long fileSize) {
        if (file == null || file.isEmpty()) {
            throw new InvalidContractException("Uploaded file must not be empty.");
        }
        if (fileSize > MAX_FILE_BYTES) {
            throw new InvalidContractException("Uploaded PDF exceeds the maximum allowed size of 10 MB.");
        }
        String lowerName = fileName.toLowerCase(Locale.ROOT);
        String contentType = file.getContentType();
        boolean validExtension = lowerName.endsWith(".pdf");
        boolean validMime = contentType == null
                || contentType.equalsIgnoreCase("application/pdf")
                || contentType.equalsIgnoreCase("application/octet-stream");
        if (!validExtension || !validMime) {
            throw new InvalidContractException("Only PDF documents (.pdf) are supported.");
        }
    }

    private String normalizeWhitespace(String rawText) {
        if (rawText == null) {
            return "";
        }
        return rawText
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
