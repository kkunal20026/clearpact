/**
 * @author Kumar.Kunal
 * File: PdfTextExtractionServiceTest.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.clearpact.exception.InvalidContractException;
import com.clearpact.model.ExtractedDocument;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class PdfTextExtractionServiceTest {

    private final PdfTextExtractionService extractionService = new PdfTextExtractionService();

    @Test
    void extractTextReadsGeneratedPdfPages() throws IOException {
        byte[] pdfBytes = createSamplePdf(
                "1. Auto-Renewal Clause: Renews automatically for 24 months.",
                "2. Liability Cap: Vendor liability is limited to 100 dollars."
        );
        MockMultipartFile multipart = new MockMultipartFile(
                "file",
                "vendor-agreement.pdf",
                "application/pdf",
                pdfBytes
        );

        ExtractedDocument document = extractionService.extractText(multipart);

        assertThat(document.fileName()).isEqualTo("vendor-agreement.pdf");
        assertThat(document.pageCount()).isEqualTo(2);
        assertThat(document.pageTexts()).hasSize(2);
        assertThat(document.fullText()).contains("Auto-Renewal Clause").contains("Liability Cap");
    }

    @Test
    void extractTextRejectsNonPdfFile() {
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "Plain text content".getBytes()
        );

        assertThatThrownBy(() -> extractionService.extractText(textFile))
                .isInstanceOf(InvalidContractException.class)
                .hasMessageContaining("Only PDF documents");
    }

    private byte[] createSamplePdf(String... pageLines) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            for (String line : pageLines) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setFont(font, 12);
                    stream.newLineAtOffset(50, 700);
                    stream.showText(line);
                    stream.endText();
                }
            }
            document.save(output);
            return output.toByteArray();
        }
    }
}
