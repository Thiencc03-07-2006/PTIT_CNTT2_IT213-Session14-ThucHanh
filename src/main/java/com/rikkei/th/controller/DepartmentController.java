package com.rikkei.th.controller;

import com.rikkei.th.dto.DepartmentResponse;
import com.rikkei.th.service.DepartmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for department data access.
 */
@Slf4j
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    /**
     * Get all departments with employee counts.
     *
     * @return list of departments
     */
    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getAllDepartments() {
        log.info("[DepartmentController] GET /api/departments");
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    /**
     * Get a department by ID.
     *
     * @param id department ID
     * @return department details
     */
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(@PathVariable Long id) {
        log.info("[DepartmentController] GET /api/departments/{}", id);
        return ResponseEntity.ok(departmentService.getDepartmentById(id));
    }
}
