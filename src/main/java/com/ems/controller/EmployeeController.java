package com.ems.controller;

import com.ems.model.Employee;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeRepository employeeRepo;
    private final DepartmentRepository deptRepo;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalEmployees", employeeRepo.count());
        model.addAttribute("activeEmployees", employeeRepo.countByStatus("ACTIVE"));
        model.addAttribute("onLeaveEmployees", employeeRepo.countByStatus("ON_LEAVE"));
        model.addAttribute("totalDepartments", deptRepo.count());
        model.addAttribute("recentEmployees", employeeRepo.findAll());
        return "dashboard";
    }

    @GetMapping("/employees")
    public String listEmployees(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();
        String cleanStatus = (status == null || status.isBlank()) ? null : status.trim();

        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;
        Pageable pageable = PageRequest.of(safePage, safeSize);

        Page<Employee> employeePage = employeeRepo.searchEmployeesPaged(cleanQ, departmentId, cleanStatus, pageable);

        model.addAttribute("activePage", "employees");
        model.addAttribute("employeePage", employeePage);
        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("departments", deptRepo.findAll());
        model.addAttribute("employee", new Employee());
        model.addAttribute("q", cleanQ);
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("selectedStatus", cleanStatus);
        return "employees";
    }

    @GetMapping("/employees/export")
    public ResponseEntity<byte[]> exportEmployeesCsv(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status) {
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();
        String cleanStatus = (status == null || status.isBlank()) ? null : status.trim();
        List<Employee> employees = employeeRepo.searchEmployees(cleanQ, departmentId, cleanStatus);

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

        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"employees.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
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

    @PostMapping("/employees")
    public String saveEmployee(@ModelAttribute Employee employee,
            @RequestParam Long departmentId,
            RedirectAttributes redirectAttrs) {
        employee.setDepartment(deptRepo.findById(departmentId).orElseThrow());
        employeeRepo.save(employee);
        redirectAttrs.addFlashAttribute("successMessage", "Employee added successfully.");
        return "redirect:/employees";
    }

    @PostMapping("/employees/update/{id}")
    public String updateEmployee(@PathVariable Long id,
            @ModelAttribute Employee formEmp,
            @RequestParam Long departmentId,
            RedirectAttributes redirectAttrs) {
        Employee existing = employeeRepo.findById(id).orElseThrow();
        existing.setEmpCode(formEmp.getEmpCode());
        existing.setFirstName(formEmp.getFirstName());
        existing.setLastName(formEmp.getLastName());
        existing.setEmail(formEmp.getEmail());
        existing.setPhone(formEmp.getPhone());
        existing.setJobTitle(formEmp.getJobTitle());
        existing.setSalary(formEmp.getSalary());
        existing.setStatus(formEmp.getStatus());
        existing.setDepartment(deptRepo.findById(departmentId).orElseThrow());
        employeeRepo.save(existing);
        redirectAttrs.addFlashAttribute("successMessage", "Employee updated successfully.");
        return "redirect:/employees";
    }

    @PostMapping("/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id,
            RedirectAttributes redirectAttrs) {
        employeeRepo.deleteById(id);
        redirectAttrs.addFlashAttribute("successMessage", "Employee deleted successfully.");
        return "redirect:/employees";
    }
}