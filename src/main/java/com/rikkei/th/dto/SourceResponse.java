package com.rikkei.th.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing a source document reference from the vector store RAG search.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SourceResponse {

    /** Content snippet from the matched document chunk. */
    private String document;

    /** Similarity score (0.0 to 1.0) — higher is more relevant. */
    private Double score;

    /** Source file name or identifier if available. */
    private String source;
}
