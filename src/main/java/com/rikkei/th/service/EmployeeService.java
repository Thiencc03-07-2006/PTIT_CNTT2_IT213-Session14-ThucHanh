package com.rikkei.th.service;

import com.rikkei.th.dto.EmployeeResponse;
import com.rikkei.th.entity.Employee;
import com.rikkei.th.exception.ResourceNotFoundException;
import com.rikkei.th.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing employee data.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Returns all employees.
     */
    public List<EmployeeResponse> getAllEmployees() {
        log.debug("[EmployeeService] Fetching all employees");
        return employeeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns an employee by ID.
     *
     * @throws ResourceNotFoundException if not found
     */
    public EmployeeResponse getEmployeeById(Long id) {
        log.debug("[EmployeeService] Fetching employee by id={}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        return toResponse(employee);
    }

    /**
     * Searches employees by keyword.
     */
    public List<EmployeeResponse> searchEmployees(String keyword) {
        log.debug("[EmployeeService] Searching employees with keyword='{}'", keyword);
        return employeeRepository.searchByKeyword(keyword)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private EmployeeResponse toResponse(Employee e) {
        return EmployeeResponse.builder()
                .id(e.getId())
                .employeeCode(e.getEmployeeCode())
                .fullName(e.getFullName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
                .position(e.getPosition())
                .salary(e.getSalary())
                .status(e.getStatus())
                .build();
    }
}
