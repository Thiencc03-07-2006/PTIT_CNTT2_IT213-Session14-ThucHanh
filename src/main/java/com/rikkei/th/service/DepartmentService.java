package com.rikkei.th.service;

import com.rikkei.th.dto.DepartmentResponse;
import com.rikkei.th.entity.Department;
import com.rikkei.th.exception.ResourceNotFoundException;
import com.rikkei.th.repository.DepartmentRepository;
import com.rikkei.th.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing department data.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    /**
     * Returns all departments with employee counts.
     */
    public List<DepartmentResponse> getAllDepartments() {
        log.debug("[DepartmentService] Fetching all departments");
        return departmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a department by ID.
     *
     * @throws ResourceNotFoundException if not found
     */
    public DepartmentResponse getDepartmentById(Long id) {
        log.debug("[DepartmentService] Fetching department by id={}", id);
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        return toResponse(dept);
    }

    private DepartmentResponse toResponse(Department d) {
        long empCount = employeeRepository.countByDepartment_Name(d.getName());
        return DepartmentResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .employeeCount((int) empCount)
                .build();
    }
}
