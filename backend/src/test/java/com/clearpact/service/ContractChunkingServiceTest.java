/**
 * @author Kumar.Kunal
 * File: ContractChunkingServiceTest.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.clearpact.config.ClearPactProperties;
import com.clearpact.exception.InvalidContractException;
import com.clearpact.model.ContractClause;
import com.clearpact.model.ExtractedDocument;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContractChunkingServiceTest {

    private ContractChunkingService chunkingService;

    @BeforeEach
    void setUp() {
        ClearPactProperties properties = new ClearPactProperties(
                new ClearPactProperties.AiProperties("ollama", 4, 60),
                new ClearPactProperties.ChunkingProperties(600, 40, 10),
                new ClearPactProperties.CorsProperties("http://localhost:5173")
        );
        chunkingService = new ContractChunkingService(properties);
    }

    @Test
    void chunkDocumentSplitsNumberedHeadingsAcrossPages() {
        String page1 = """
                1. Term and Auto-Renewal
                This Agreement shall automatically renew for successive twelve-month terms unless cancelled ninety days prior.

                2. Fees and Pricing
                Vendor reserves the right to increase subscription fees at its sole discretion with fifteen days notice.
                """;
        String page2 = """
                3. Limitation of Liability
                Vendor's aggregate liability shall not exceed one hundred dollars under any circumstances whatsoever.
                """;

        ExtractedDocument doc = new ExtractedDocument("msa.pdf", 2, page1 + "\n\n" + page2, List.of(page1, page2));
        List<ContractClause> clauses = chunkingService.chunkDocument(doc);

        assertThat(clauses).hasSize(3);
        assertThat(clauses.get(0).heading()).contains("1. Term and Auto-Renewal");
        assertThat(clauses.get(0).pageNumber()).isEqualTo(1);
        assertThat(clauses.get(2).heading()).contains("3. Limitation of Liability");
        assertThat(clauses.get(2).pageNumber()).isEqualTo(2);
    }

    @Test
    void chunkDocumentSplitsOversizedParagraphIntoParts() {
        String repeatedSentence = "Customer assumes all liability for indirect and consequential damages. ";
        String oversizedText = "1. Broad Liability\n" + repeatedSentence.repeat(18);
        ExtractedDocument doc = chunkingService.fromPlainText("large.txt", oversizedText);

        List<ContractClause> clauses = chunkingService.chunkDocument(doc);

        assertThat(clauses.size()).isGreaterThan(1);
        assertThat(clauses.get(0).clauseId()).isEqualTo("CLAUSE-1");
        assertThat(clauses.get(1).heading()).contains("(Part 2)");
    }

    @Test
    void fromPlainTextRejectsBlankInput() {
        assertThatThrownBy(() -> chunkingService.fromPlainText("empty.txt", "   "))
                .isInstanceOf(InvalidContractException.class)
                .hasMessageContaining("must not be empty");
    }
}
