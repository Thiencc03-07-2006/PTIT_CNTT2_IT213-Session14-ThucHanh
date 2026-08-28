package com.rikkei.th.controller;

import com.rikkei.th.dto.DocumentResponse;
import com.rikkei.th.service.DocumentService;
import com.rikkei.th.service.IngestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST controller for internal document management and ingestion.
 */
@Slf4j
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final IngestService ingestService;

    public DocumentController(DocumentService documentService, IngestService ingestService) {
        this.documentService = documentService;
        this.ingestService = ingestService;
    }

    /**
     * Upload and ingest a document into the vector store.
     *
     * @param file        the file to upload (PDF, DOCX, or TXT)
     * @param description optional description of the document
     * @return metadata of the ingested document
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> uploadAndIngest(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {

        log.info("[DocumentController] POST /api/documents/upload - file='{}', size={}",
                file.getOriginalFilename(), file.getSize());
        DocumentResponse response = ingestService.ingest(file, description);
        return ResponseEntity.ok(response);
    }

    /**
     * Ingest a document from an already-uploaded file path (alias for upload).
     * Kept for API symmetry as per spec.
     *
     * @param file        the file to ingest
     * @param description optional description
     * @return ingestion result
     */
    @PostMapping(value = "/ingest", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> ingest(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {

        log.info("[DocumentController] POST /api/documents/ingest - file='{}'", file.getOriginalFilename());
        DocumentResponse response = ingestService.ingest(file, description);
        return ResponseEntity.ok(response);
    }

    /**
     * List all active ingested documents.
     *
     * @return list of document metadata
     */
    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {
        log.info("[DocumentController] GET /api/documents");
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    /**
     * Search documents by keyword.
     *
     * @param keyword the search keyword
     * @return list of matching documents
     */
    @GetMapping("/search")
    public ResponseEntity<List<DocumentResponse>> searchDocuments(
            @RequestParam("q") String keyword) {
        log.info("[DocumentController] GET /api/documents/search?q='{}'", keyword);
        return ResponseEntity.ok(documentService.searchDocuments(keyword));
    }

    /**
     * Soft-delete a document by ID.
     *
     * @param id the document ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        log.info("[DocumentController] DELETE /api/documents/{}", id);
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}
