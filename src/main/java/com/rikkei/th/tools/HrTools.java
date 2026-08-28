package com.rikkei.th.tools;

import com.rikkei.th.dto.DepartmentResponse;
import com.rikkei.th.dto.EmployeeResponse;
import com.rikkei.th.dto.LeaveRequestResponse;
import com.rikkei.th.entity.Department;
import com.rikkei.th.entity.Employee;
import com.rikkei.th.entity.LeaveRequest;
import com.rikkei.th.repository.DepartmentRepository;
import com.rikkei.th.repository.EmployeeRepository;
import com.rikkei.th.repository.LeaveRequestRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Spring AI Tool Calling component providing 5 tools for querying
 * employee, department, and leave request data.
 *
 * <p>Each method is annotated with {@link Tool} so Spring AI
 * can invoke them automatically during chat completions.</p>
 */
@Slf4j
@Component
public class HrTools {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public HrTools(EmployeeRepository employeeRepository,
                   DepartmentRepository departmentRepository,
                   LeaveRequestRepository leaveRequestRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    // =====================================================================
    // Tool 1 — searchEmployee
    // =====================================================================

    /**
     * Tool 1: Search for an employee by their full name.
     *
     * @param fullName the partial or full name of the employee to search for
     * @return a list of matching employees with their details
     */
    @Tool(description = "Tìm kiếm thông tin nhân viên theo tên đầy đủ hoặc một phần tên. "
            + "Trả về thông tin chi tiết: mã nhân viên, tên, email, điện thoại, phòng ban, chức vụ, lương, trạng thái.")
    public List<EmployeeResponse> searchEmployee(String fullName) {
        log.info("[Tool] searchEmployee called with fullName='{}'", fullName);
        List<Employee> employees = employeeRepository.findByFullName(fullName);
        log.info("[Tool] searchEmployee found {} result(s)", employees.size());
        return employees.stream().map(this::toEmployeeResponse).toList();
    }

    // =====================================================================
    // Tool 2 — searchDepartment
    // =====================================================================

    /**
     * Tool 2: Search for a department by name.
     *
     * @param name the partial or full department name to search for
     * @return a list of matching departments with employee count
     */
    @Tool(description = "Tìm kiếm thông tin phòng ban theo tên. "
            + "Trả về tên phòng ban, mô tả và số lượng nhân viên hiện tại.")
    public List<DepartmentResponse> searchDepartment(String name) {
        log.info("[Tool] searchDepartment called with name='{}'", name);
        List<Department> departments = departmentRepository.searchByKeyword(name);
        log.info("[Tool] searchDepartment found {} result(s)", departments.size());
        return departments.stream().map(this::toDepartmentResponse).toList();
    }

    // =====================================================================
    // Tool 3 — countEmployeesByDepartment
    // =====================================================================

    /**
     * Tool 3: Count the number of employees in a given department.
     *
     * @param departmentName the name of the department
     * @return a summary string with the count
     */
    @Tool(description = "Đếm số lượng nhân viên trong một phòng ban cụ thể theo tên phòng ban. "
            + "Trả về số lượng nhân viên đang làm việc trong phòng ban đó.")
    public String countEmployeesByDepartment(String departmentName) {
        log.info("[Tool] countEmployeesByDepartment called with departmentName='{}'", departmentName);
        long count = employeeRepository.countByDepartment_Name(departmentName);
        log.info("[Tool] countEmployeesByDepartment: {} employee(s) in '{}'", count, departmentName);
        return String.format("Phòng ban '%s' hiện có %d nhân viên.", departmentName, count);
    }

    // =====================================================================
    // Tool 4 — findLeaveRequests
    // =====================================================================

    /**
     * Tool 4: Find all leave requests for an employee by name.
     *
     * @param employeeName the partial or full name of the employee
     * @return a list of leave requests with dates, duration and status
     */
    @Tool(description = "Tìm tất cả đơn nghỉ phép của một nhân viên theo tên. "
            + "Trả về danh sách các đơn nghỉ phép bao gồm: ngày bắt đầu, ngày kết thúc, "
            + "số ngày nghỉ, lý do và trạng thái phê duyệt. "
            + "Cũng tính tổng số ngày nghỉ đã được phê duyệt trong năm hiện tại.")
    public LeaveRequestSummary findLeaveRequests(String employeeName) {
        log.info("[Tool] findLeaveRequests called with employeeName='{}'", employeeName);
        List<LeaveRequest> requests = leaveRequestRepository.findByEmployeeFullName(employeeName);
        log.info("[Tool] findLeaveRequests found {} request(s) for '{}'", requests.size(), employeeName);

        int currentYear = LocalDate.now().getYear();
        long totalApprovedDaysThisYear = requests.stream()
                .filter(lr -> "APPROVED".equalsIgnoreCase(lr.getStatus()))
                .filter(lr -> lr.getStartDate().getYear() == currentYear)
                .mapToLong(lr -> ChronoUnit.DAYS.between(lr.getStartDate(), lr.getEndDate()) + 1)
                .sum();

        List<LeaveRequestResponse> responses = requests.stream()
                .map(this::toLeaveRequestResponse)
                .toList();

        return new LeaveRequestSummary(employeeName, responses, totalApprovedDaysThisYear, currentYear);
    }

    // =====================================================================
    // Tool 5 — findEmployeesByDepartment
    // =====================================================================

    /**
     * Tool 5: Find all employees belonging to a specific department.
     *
     * @param departmentName the name of the department
     * @return a list of employees in that department
     */
    @Tool(description = "Tìm danh sách tất cả nhân viên thuộc một phòng ban cụ thể theo tên phòng ban. "
            + "Trả về thông tin chi tiết của từng nhân viên trong phòng ban đó.")
    public List<EmployeeResponse> findEmployeesByDepartment(String departmentName) {
        log.info("[Tool] findEmployeesByDepartment called with departmentName='{}'", departmentName);
        List<Employee> employees = employeeRepository.findByDepartmentName(departmentName);
        log.info("[Tool] findEmployeesByDepartment found {} employee(s) in '{}'", employees.size(), departmentName);
        return employees.stream().map(this::toEmployeeResponse).toList();
    }

    // =====================================================================
    // Private mapping helpers
    // =====================================================================

    private EmployeeResponse toEmployeeResponse(Employee e) {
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

    private DepartmentResponse toDepartmentResponse(Department d) {
        return DepartmentResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .employeeCount(d.getEmployees().size())
                .build();
    }

    private LeaveRequestResponse toLeaveRequestResponse(LeaveRequest lr) {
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

    // =====================================================================
    // Inner record for Tool 4 response
    // =====================================================================

    /**
     * Aggregated summary of leave requests for an employee.
     */
    public record LeaveRequestSummary(
            String employeeName,
            List<LeaveRequestResponse> leaveRequests,
            long totalApprovedDaysThisYear,
            int year
    ) {}
}
