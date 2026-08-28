package com.rikkei.th.controller;

import com.rikkei.th.dto.EmployeeResponse;
import com.rikkei.th.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for employee data access.
 */
@Slf4j
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Get all employees, optionally filtering by keyword.
     *
     * @param keyword optional search keyword
     * @return list of employees
     */
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees(
            @RequestParam(value = "keyword", required = false) String keyword) {
        log.info("[EmployeeController] GET /api/employees - keyword='{}'", keyword);
        if (keyword != null && !keyword.isBlank()) {
            return ResponseEntity.ok(employeeService.searchEmployees(keyword));
        }
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    /**
     * Get an employee by their ID.
     *
     * @param id the employee ID
     * @return the employee details
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id) {
        log.info("[EmployeeController] GET /api/employees/{}", id);
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }
}
