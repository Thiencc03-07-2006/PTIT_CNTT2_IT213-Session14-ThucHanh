package com.rikkei.th.repository;

import com.rikkei.th.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Department} entity.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * Find a department by its exact name (case-insensitive).
     */
    Optional<Department> findByNameIgnoreCase(String name);

    /**
     * Search departments by keyword in name or description.
     */
    @Query("SELECT d FROM Department d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(d.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Department> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Check if a department name already exists.
     */
    boolean existsByNameIgnoreCase(String name);
}
