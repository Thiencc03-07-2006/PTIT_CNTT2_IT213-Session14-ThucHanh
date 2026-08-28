package com.rikkei.th.service;

import com.rikkei.th.dto.DocumentResponse;
import com.rikkei.th.entity.InternalDocument;
import com.rikkei.th.exception.ResourceNotFoundException;
import com.rikkei.th.repository.InternalDocumentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing internal document metadata (CRUD operations).
 *
 * <p>Document ingestion (embedding + vector store) is handled separately
 * by {@link IngestService}.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class DocumentService {

    private final InternalDocumentRepository documentRepository;

    public DocumentService(InternalDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    /**
     * Returns all active documents.
     */
    public List<DocumentResponse> getAllDocuments() {
        log.debug("[DocumentService] Fetching all active documents");
        return documentRepository.findByStatus("ACTIVE")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a specific document by ID.
     *
     * @throws ResourceNotFoundException if not found
     */
    public DocumentResponse getDocumentById(Long id) {
        log.debug("[DocumentService] Fetching document by id={}", id);
        InternalDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
        return toResponse(doc);
    }

    /**
     * Searches documents by keyword in file name or description.
     */
    public List<DocumentResponse> searchDocuments(String keyword) {
        log.debug("[DocumentService] Searching documents with keyword='{}'", keyword);
        return documentRepository.searchByKeyword(keyword)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Soft-deletes a document by setting its status to DELETED.
     *
     * @throws ResourceNotFoundException if not found
     */
    @Transactional
    public void deleteDocument(Long id) {
        log.info("[DocumentService] Soft-deleting document id={}", id);
        InternalDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
        doc.setStatus("DELETED");
        documentRepository.save(doc);
        log.info("[DocumentService] Document id={} marked as DELETED", id);
    }

    /**
     * Saves a new document metadata record.
     */
    @Transactional
    public DocumentResponse saveDocument(InternalDocument document) {
        InternalDocument saved = documentRepository.save(document);
        log.info("[DocumentService] Saved document metadata: id={}, fileName='{}'",
                saved.getId(), saved.getFileName());
        return toResponse(saved);
    }

    private DocumentResponse toResponse(InternalDocument doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .fileName(doc.getFileName())
                .fileType(doc.getFileType())
                .fileSize(doc.getFileSize())
                .description(doc.getDescription())
                .uploadedAt(doc.getUploadedAt())
                .status(doc.getStatus())
                .build();
    }
}
