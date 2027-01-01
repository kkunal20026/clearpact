/**
 * @author Kumar.Kunal
 * File: ContractChunkingService.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import com.clearpact.config.ClearPactProperties;
import com.clearpact.exception.InvalidContractException;
import com.clearpact.model.ContractClause;
import com.clearpact.model.ExtractedDocument;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ContractChunkingService {

    private static final Logger logger = LoggerFactory.getLogger(ContractChunkingService.class);

    private static final Pattern HEADING_PATTERN = Pattern.compile(
            "^(?:(?:ARTICLE|SECTION|CLAUSE)\\s+[IVXLC0-9]+(?:\\.[0-9]+)*\\.?\\s*[-:.]?\\s*.*|"
                    + "[0-9]{1,2}(?:\\.[0-9]{1,2})*\\.?\\s+[A-Z][^\\n]{2,100})$");

    private final ClearPactProperties properties;

    public ContractChunkingService(ClearPactProperties properties) {
        this.properties = properties;
    }

    public List<ContractClause> chunkDocument(ExtractedDocument document) {
        logger.debug("Entering chunkDocument for fileName={} pageCount={}",
                document.fileName(), document.pageCount());

        int maxClauseChars = properties.chunking().maxClauseChars();
        int minClauseChars = properties.chunking().minClauseChars();
        int maxClauses = properties.chunking().maxClausesPerContract();

        List<RawClause> rawClauses = new ArrayList<>();
        String currentHeading = "General Provisions";
        StringBuilder currentBuffer = new StringBuilder();
        int currentPage = 1;

        for (int i = 0; i < document.pageTexts().size(); i++) {
            int pageNumber = i + 1;
            String pageText = document.pageTexts().get(i);
            if (pageText == null || pageText.isBlank()) {
                continue;
            }

            String[] paragraphs = pageText.split("\\n\\s*\\n");
            for (String rawParagraph : paragraphs) {
                String paragraph = rawParagraph.trim();
                if (paragraph.isBlank()) {
                    continue;
                }

                String firstLine = extractFirstLine(paragraph);
                boolean startsNewSection = isHeadingLine(firstLine);

                if (startsNewSection && currentBuffer.length() >= minClauseChars) {
                    flushBuffer(rawClauses, currentHeading, currentPage, currentBuffer, maxClauseChars);
                    currentHeading = cleanHeading(firstLine);
                    currentPage = pageNumber;
                } else if (startsNewSection && currentBuffer.isEmpty()) {
                    currentHeading = cleanHeading(firstLine);
                    currentPage = pageNumber;
                } else if (currentBuffer.isEmpty()) {
                    currentPage = pageNumber;
                }

                if (!currentBuffer.isEmpty() && currentBuffer.length() + paragraph.length() + 2 > maxClauseChars) {
                    flushBuffer(rawClauses, currentHeading, currentPage, currentBuffer, maxClauseChars);
                    currentPage = pageNumber;
                }

                if (!currentBuffer.isEmpty()) {
                    currentBuffer.append("\n\n");
                }
                currentBuffer.append(paragraph);
            }
        }

        if (!currentBuffer.isEmpty()) {
            flushBuffer(rawClauses, currentHeading, currentPage, currentBuffer, maxClauseChars);
        }

        List<ContractClause> clauses = new ArrayList<>();
        int limit = Math.min(rawClauses.size(), maxClauses);
        for (int index = 0; index < limit; index++) {
            RawClause raw = rawClauses.get(index);
            int clauseNumber = index + 1;
            clauses.add(new ContractClause(
                    "CLAUSE-" + clauseNumber,
                    clauseNumber,
                    raw.heading(),
                    raw.pageNumber(),
                    raw.text()
            ));
        }

        if (clauses.isEmpty()) {
            throw new InvalidContractException("Could not extract any auditable clauses from the contract.");
        }

        logger.info("Chunked document fileName={} into clauseCount={} (rawCount={})",
                document.fileName(), clauses.size(), rawClauses.size());
        return List.copyOf(clauses);
    }

    public ExtractedDocument fromPlainText(String contractName, String contractText) {
        logger.debug("Entering fromPlainText for contractName={} textLength={}",
                contractName, contractText != null ? contractText.length() : 0);

        if (contractText == null || contractText.isBlank()) {
            throw new InvalidContractException("Contract text must not be empty.");
        }
        String normalized = contractText
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .trim();
        return new ExtractedDocument(contractName, 1, normalized, List.of(normalized));
    }

    private void flushBuffer(
            List<RawClause> target,
            String heading,
            int pageNumber,
            StringBuilder buffer,
            int maxClauseChars) {
        String content = buffer.toString().trim();
        buffer.setLength(0);
        if (content.isBlank()) {
            return;
        }
        if (content.length() <= maxClauseChars) {
            target.add(new RawClause(heading, pageNumber, content));
            return;
        }

        int start = 0;
        int part = 1;
        while (start < content.length()) {
            int end = Math.min(start + maxClauseChars, content.length());
            if (end < content.length()) {
                int lastPeriod = content.lastIndexOf(". ", end);
                if (lastPeriod > start + (maxClauseChars / 2)) {
                    end = lastPeriod + 1;
                }
            }
            String segment = content.substring(start, end).trim();
            if (!segment.isBlank()) {
                String segmentHeading = part == 1 ? heading : heading + " (Part " + part + ")";
                target.add(new RawClause(segmentHeading, pageNumber, segment));
                part++;
            }
            start = end;
        }
    }

    private String extractFirstLine(String paragraph) {
        int newlineIndex = paragraph.indexOf('\n');
        return newlineIndex >= 0 ? paragraph.substring(0, newlineIndex).trim() : paragraph.trim();
    }

    private boolean isHeadingLine(String line) {
        if (line.length() > 110) {
            return false;
        }
        Matcher matcher = HEADING_PATTERN.matcher(line);
        return matcher.matches();
    }

    private String cleanHeading(String rawHeading) {
        String cleaned = rawHeading.replaceAll("\\s+", " ").trim();
        return cleaned.length() > 90 ? cleaned.substring(0, 90).trim() : cleaned;
    }

    private record RawClause(String heading, int pageNumber, String text) {
    }
}
