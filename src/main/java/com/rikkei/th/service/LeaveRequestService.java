package com.rikkei.th.service;

import com.rikkei.th.dto.LeaveRequestResponse;
import com.rikkei.th.entity.LeaveRequest;
import com.rikkei.th.repository.LeaveRequestRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service for managing leave request data.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
    }

    /**
     * Returns all leave requests.
     */
    public List<LeaveRequestResponse> getAllLeaveRequests() {
        log.debug("[LeaveRequestService] Fetching all leave requests");
        return leaveRequestRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns leave requests by employee name (partial match).
     */
    public List<LeaveRequestResponse> getByEmployeeName(String name) {
        log.debug("[LeaveRequestService] Fetching leave requests for employee name='{}'", name);
        return leaveRequestRepository.findByEmployeeFullName(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns leave requests by status.
     */
    public List<LeaveRequestResponse> getByStatus(String status) {
        log.debug("[LeaveRequestService] Fetching leave requests with status='{}'", status);
        return leaveRequestRepository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private LeaveRequestResponse toResponse(LeaveRequest lr) {
        long days = ChronoUnit.DAYS.between(lr.getStartDate(), lr.getEndDate()) + 1;
        return LeaveRequestResponse.builder()
                .id(lr.getId())
                .employeeId(lr.getEmployee() != null ? lr.getEmployee().getId() : null)
                .employeeName(lr.getEmployee() != null ? lr.getEmployee().getFullName() : null)
                .startDate(lr.getStartDate())
                .endDate(lr.getEndDate())
                .durationDays(days)
                .reason(lr.getReason())
                .status(lr.getStatus())
                .build();
    }
}
