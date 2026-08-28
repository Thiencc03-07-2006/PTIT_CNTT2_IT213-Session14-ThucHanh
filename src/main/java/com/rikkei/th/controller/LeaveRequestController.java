package com.rikkei.th.controller;

import com.rikkei.th.dto.LeaveRequestResponse;
import com.rikkei.th.service.LeaveRequestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for leave request data access.
 */
@Slf4j
@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    public LeaveRequestController(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    /**
     * Get all leave requests, optionally filtered by employee name or status.
     *
     * @param employeeName optional employee name filter
     * @param status       optional status filter (APPROVED, PENDING, REJECTED)
     * @return list of leave requests
     */
    @GetMapping
    public ResponseEntity<List<LeaveRequestResponse>> getAllLeaveRequests(
            @RequestParam(value = "employee", required = false) String employeeName,
            @RequestParam(value = "status", required = false) String status) {

        log.info("[LeaveRequestController] GET /api/leave-requests - employee='{}', status='{}'",
                employeeName, status);

        if (employeeName != null && !employeeName.isBlank()) {
            return ResponseEntity.ok(leaveRequestService.getByEmployeeName(employeeName));
        }
        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(leaveRequestService.getByStatus(status));
        }
        return ResponseEntity.ok(leaveRequestService.getAllLeaveRequests());
    }
}
