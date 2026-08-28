package com.rikkei.th.repository;

import com.rikkei.th.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link LeaveRequest} entity.
 */
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    /**
     * Find all leave requests for a given employee ID.
     */
    List<LeaveRequest> findByEmployeeId(Long employeeId);

    /**
     * Find leave requests by employee's full name (partial match, case-insensitive).
     */
    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "LOWER(lr.employee.fullName) LIKE LOWER(CONCAT('%', :employeeName, '%'))")
    List<LeaveRequest> findByEmployeeFullName(@Param("employeeName") String employeeName);

    /**
     * Find leave requests by status.
     */
    List<LeaveRequest> findByStatus(String status);

    /**
     * Find leave requests by employee ID and status.
     */
    List<LeaveRequest> findByEmployeeIdAndStatus(Long employeeId, String status);

    /**
     * Count approved leave days for a specific employee in a given year.
     */
    @Query(value = """
            SELECT COALESCE(SUM(end_date - start_date + 1), 0)
            FROM leave_request
            WHERE employee_id = :employeeId
              AND status = 'APPROVED'
              AND EXTRACT(YEAR FROM start_date) = :year
            """, nativeQuery = true)
    long countApprovedLeaveDaysByEmployeeAndYear(@Param("employeeId") Long employeeId,
                                                  @Param("year") int year);
}
