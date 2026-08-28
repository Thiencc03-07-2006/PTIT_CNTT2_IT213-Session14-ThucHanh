package com.rikkei.th.service;

import com.rikkei.th.dto.DocumentResponse;
import com.rikkei.th.entity.InternalDocument;
import com.rikkei.th.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * Service responsible for ingesting documents into the PGVector store.
 *
 * <p>Ingestion pipeline:
 * <pre>
 * MultipartFile
 *   ↓ Resource
 *   ↓ PagePdfDocumentReader / TikaDocumentReader
 *   ↓ TokenTextSplitter (chunkSize=600, minChunkSizeChars=120)
 *   ↓ EmbeddingModel (text-embedding-3-small via OpenRouter)
 *   ↓ PgVectorStore
 * </pre>
 */
@Slf4j
@Service
public class IngestService {

    private static final int CHUNK_SIZE = 600;
    private static final int MIN_CHUNK_SIZE_CHARS = 120;
    private static final int MIN_CHUNK_LENGTH_TO_EMBED = 5;
    private static final int MAX_NUM_CHUNKS = 10000;

    private final VectorStore vectorStore;
    private final DocumentService documentService;

    public IngestService(VectorStore vectorStore, DocumentService documentService) {
        this.vectorStore = vectorStore;
        this.documentService = documentService;
    }

    /**
     * Ingests a {@link MultipartFile} into the PGVector store.
     *
     * <p>Supports PDF, DOCX, and TXT file types. The document metadata
     * is saved to the relational database alongside the vector embeddings.
     *
     * @param file        the uploaded file
     * @param description optional human-readable description
     * @return the saved {@link DocumentResponse} metadata record
     * @throws ValidationException if the file type is unsupported or the file is empty
     */
    public DocumentResponse ingest(MultipartFile file, String description) {
        log.info("[IngestService] Starting ingestion for file='{}'", file.getOriginalFilename());

        validateFile(file);

        String fileName = file.getOriginalFilename();
        String fileType = detectFileType(fileName);

        try {
            Resource resource = file.getResource();
            List<Document> chunks = readAndChunk(resource, fileName, fileType);
            log.info("[IngestService] Split '{}' into {} chunk(s)", fileName, chunks.size());

            vectorStore.add(chunks);
            log.info("[IngestService] Added {} chunk(s) to VectorStore", chunks.size());

            InternalDocument docMeta = new InternalDocument();
            docMeta.setFileName(fileName);
            docMeta.setFileType(fileType);
            docMeta.setFileSize(file.getSize());
            docMeta.setDescription(description);
            docMeta.setStatus("ACTIVE");

            DocumentResponse saved = documentService.saveDocument(docMeta);
            log.info("[IngestService] Ingestion complete: docId={}, fileName='{}'", saved.getId(), fileName);
            return saved;

        } catch (Exception ex) {
            log.error("[IngestService] Error ingesting file '{}'", fileName, ex);
            throw new RuntimeException("Failed to ingest document: " + ex.getMessage(), ex);
        }
    }

    /**
     * Reads a resource and splits it into text chunks based on file type.
     */
    private List<Document> readAndChunk(Resource resource, String fileName, String fileType) throws IOException {
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(CHUNK_SIZE)
                .withMinChunkSizeChars(MIN_CHUNK_SIZE_CHARS)
                .withMinChunkLengthToEmbed(MIN_CHUNK_LENGTH_TO_EMBED)
                .withMaxNumChunks(MAX_NUM_CHUNKS)
                .withKeepSeparator(true)
                .build();

        List<Document> rawDocs;
        if ("PDF".equalsIgnoreCase(fileType)) {
            PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                    .withPageExtractedTextFormatter(ExtractedTextFormatter.builder().build())
                    .withPagesPerDocument(1)
                    .build();

            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource, config);
            rawDocs = pdfReader.read();
            log.debug("[IngestService] PDF reader produced {} page document(s)", rawDocs.size());
        } else {
            // TikaDocumentReader handles DOCX, TXT, XLSX, HTML, etc.
            TikaDocumentReader tikaReader = new TikaDocumentReader(resource);
            rawDocs = tikaReader.read();
            log.debug("[IngestService] Tika reader produced {} document(s)", rawDocs.size());
        }

        // Add source metadata to each document
        rawDocs.forEach(doc -> doc.getMetadata().put("source", fileName));

        return splitter.apply(rawDocs);
    }

    /**
     * Validates that the file is non-empty and has a supported type.
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ValidationException("Uploaded file is empty.");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            throw new ValidationException("File name is missing.");
        }

        String ext = getExtension(fileName).toLowerCase();
        if (!List.of("pdf", "docx", "doc", "txt", "xlsx", "html").contains(ext)) {
            throw new ValidationException(
                    "Unsupported file type: '" + ext + "'. Supported types: PDF, DOCX, TXT, XLSX, HTML.");
        }
    }

    private String detectFileType(String fileName) {
        if (fileName == null) return "UNKNOWN";
        String ext = getExtension(fileName).toLowerCase();
        return switch (ext) {
            case "pdf" -> "PDF";
            case "docx", "doc" -> "DOCX";
            case "txt" -> "TXT";
            case "xlsx", "xls" -> "XLSX";
            default -> ext.toUpperCase();
        };
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex >= 0 ? fileName.substring(dotIndex + 1) : "";
    }
}
