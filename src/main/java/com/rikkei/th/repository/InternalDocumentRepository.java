package com.rikkei.th.repository;

import com.rikkei.th.entity.InternalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link InternalDocument} entity.
 */
@Repository
public interface InternalDocumentRepository extends JpaRepository<InternalDocument, Long> {

    /**
     * Find all active documents.
     */
    List<InternalDocument> findByStatus(String status);

    /**
     * Search documents by keyword in file name or description.
     */
    @Query("SELECT d FROM InternalDocument d WHERE " +
           "LOWER(d.fileName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<InternalDocument> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Check if a document with the given file name already exists.
     */
    boolean existsByFileName(String fileName);
}
