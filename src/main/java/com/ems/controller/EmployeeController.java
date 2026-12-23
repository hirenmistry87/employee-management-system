package com.ems.controller;

import com.ems.model.Employee;
import com.ems.service.DepartmentService;
import com.ems.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalEmployees", employeeService.countAll());
        model.addAttribute("activeEmployees", employeeService.countByStatus("ACTIVE"));
        model.addAttribute("onLeaveEmployees", employeeService.countByStatus("ON_LEAVE"));
        model.addAttribute("totalDepartments", departmentService.countAll());
        model.addAttribute("recentEmployees", employeeService.findAll());
        return "dashboard";
    }

    @GetMapping("/employees")
    public String listEmployees(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<Employee> employeePage = employeeService.searchPaged(q, departmentId, status, page, size);

        model.addAttribute("activePage", "employees");
        model.addAttribute("employeePage", employeePage);
        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("employee", new Employee());
        model.addAttribute("q", (q == null || q.isBlank()) ? null : q.trim());
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("selectedStatus", (status == null || status.isBlank()) ? null : status.trim());
        return "employees";
    }

    @GetMapping("/employees/export")
    public ResponseEntity<byte[]> exportEmployeesCsv(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status) {
        List<Employee> employees = employeeService.searchAll(q, departmentId, status);

        StringBuilder csv = new StringBuilder();
        csv.append("Employee Code,First Name,Last Name,Email,Phone,Department,Job Title,Salary,Status,Hire Date\n");
        for (Employee e : employees) {
            csv.append(csvEscape(e.getEmpCode())).append(',')
                    .append(csvEscape(e.getFirstName())).append(',')
                    .append(csvEscape(e.getLastName())).append(',')
                    .append(csvEscape(e.getEmail())).append(',')
                    .append(csvEscape(e.getPhone())).append(',')
                    .append(csvEscape(e.getDepartment() != null ? e.getDepartment().getName() : "")).append(',')
                    .append(csvEscape(e.getJobTitle())).append(',')
                    .append(e.getSalary() != null ? e.getSalary() : "").append(',')
                    .append(csvEscape(e.getStatus())).append(',')
                    .append(e.getHireDate() != null ? e.getHireDate() : "")
                    .append('\n');
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"employees.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/employees")
    public String saveEmployee(@ModelAttribute Employee employee,
            @RequestParam Long departmentId,
            RedirectAttributes redirectAttrs) {
        employeeService.create(employee, departmentId);
        redirectAttrs.addFlashAttribute("successMessage", "Employee added successfully.");
        return "redirect:/employees";
    }

    @PostMapping("/employees/update/{id}")
    public String updateEmployee(@PathVariable Long id,
            @ModelAttribute Employee formEmp,
            @RequestParam Long departmentId,
            RedirectAttributes redirectAttrs) {
        employeeService.update(id, formEmp, departmentId);
        redirectAttrs.addFlashAttribute("successMessage", "Employee updated successfully.");
        return "redirect:/employees";
    }

    @PostMapping("/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id,
            RedirectAttributes redirectAttrs) {
        employeeService.delete(id);
        redirectAttrs.addFlashAttribute("successMessage", "Employee deleted successfully.");
        return "redirect:/employees";
    }

    private String csvEscape(String value) {
        if (value == null)
            return "";
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}