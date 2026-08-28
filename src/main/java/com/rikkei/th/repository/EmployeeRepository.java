package com.rikkei.th.repository;

import com.rikkei.th.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Employee} entity.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Find an employee by exact full name (case-insensitive).
     */
    Optional<Employee> findByFullNameIgnoreCase(String fullName);

    /**
     * Find employees whose full name contains the given keyword.
     */
    @Query("SELECT e FROM Employee e WHERE LOWER(e.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))")
    List<Employee> findByFullName(@Param("fullName") String fullName);

    /**
     * Find all employees belonging to a department by department name.
     */
    @Query("SELECT e FROM Employee e WHERE LOWER(e.department.name) LIKE LOWER(CONCAT('%', :departmentName, '%'))")
    List<Employee> findByDepartmentName(@Param("departmentName") String departmentName);

    /**
     * Count employees in a specific department by department name.
     */
    @Query("SELECT COUNT(e) FROM Employee e WHERE LOWER(e.department.name) = LOWER(:departmentName)")
    long countByDepartment_Name(@Param("departmentName") String departmentName);

    /**
     * Search employees by keyword across multiple fields.
     */
    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.position) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Employee> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Find employees by their status.
     */
    List<Employee> findByStatus(String status);

    /**
     * Find employee by unique employee code.
     */
    Optional<Employee> findByEmployeeCode(String employeeCode);
}
