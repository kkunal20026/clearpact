/**
 * @author Kumar.Kunal
 * File: ContractAuditController.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.controller;

import com.clearpact.dto.AuditRequestText;
import com.clearpact.dto.AuditResponse;
import com.clearpact.dto.SampleContractDto;
import com.clearpact.exception.InvalidContractException;
import com.clearpact.model.ExtractedDocument;
import com.clearpact.model.PolicyRule;
import com.clearpact.service.ClauseAuditorService;
import com.clearpact.service.ContractChunkingService;
import com.clearpact.service.PdfTextExtractionService;
import com.clearpact.service.PolicyPlaybookService;
import com.clearpact.service.SampleContractService;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/audits")
public class ContractAuditController {

    private static final Logger logger = LoggerFactory.getLogger(ContractAuditController.class);

    private final PdfTextExtractionService pdfExtractionService;
    private final ContractChunkingService chunkingService;
    private final ClauseAuditorService clauseAuditorService;
    private final PolicyPlaybookService playbookService;
    private final SampleContractService sampleContractService;

    public ContractAuditController(
            PdfTextExtractionService pdfExtractionService,
            ContractChunkingService chunkingService,
            ClauseAuditorService clauseAuditorService,
            PolicyPlaybookService playbookService,
            SampleContractService sampleContractService) {
        this.pdfExtractionService = pdfExtractionService;
        this.chunkingService = chunkingService;
        this.clauseAuditorService = clauseAuditorService;
        this.playbookService = playbookService;
        this.sampleContractService = sampleContractService;
    }

    @PostMapping(value = "/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AuditResponse> auditPdf(@RequestPart("file") MultipartFile file) {
        String fileName = file != null && file.getOriginalFilename() != null
                ? file.getOriginalFilename()
                : "unnamed.pdf";
        long sizeBytes = file != null ? file.getSize() : 0L;
        logger.debug("Entering auditPdf fileName={} sizeBytes={}", fileName, sizeBytes);

        ExtractedDocument extracted = pdfExtractionService.extractText(file);
        AuditResponse response = clauseAuditorService.auditDocument(extracted);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/text", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuditResponse> auditText(@Valid @RequestBody AuditRequestText request) {
        logger.debug("Entering auditText contractName={} textLength={}",
                request.contractName(), request.contractText().length());

        ExtractedDocument document = chunkingService.fromPlainText(request.contractName(), request.contractText());
        AuditResponse response = clauseAuditorService.auditDocument(document);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/samples/{sampleId}")
    public ResponseEntity<AuditResponse> auditSample(@PathVariable String sampleId) {
        logger.debug("Entering auditSample sampleId={}", sampleId);

        SampleContractDto sample = sampleContractService.findById(sampleId)
                .orElseThrow(() -> new InvalidContractException("Unknown sample contract id: " + sampleId));
        ExtractedDocument document = chunkingService.fromPlainText(sample.title(), sample.content());
        AuditResponse response = clauseAuditorService.auditDocument(document);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/samples")
    public ResponseEntity<List<SampleContractDto>> listSamples() {
        logger.debug("Entering listSamples");
        return ResponseEntity.ok(sampleContractService.listSamples());
    }

    @GetMapping("/playbook")
    public ResponseEntity<List<PolicyRule>> getPlaybook() {
        logger.debug("Entering getPlaybook");
        return ResponseEntity.ok(playbookService.getAllRules());
    }
}
