package com.ems.controller;

import com.ems.model.Department;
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
@RequestMapping("/departments")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentRepository deptRepo;
    private final EmployeeRepository employeeRepo;

    @GetMapping
    public String listDepartments(@RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();

        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;
        Pageable pageable = PageRequest.of(safePage, safeSize);

        Page<Department> deptPage = deptRepo.searchDepartmentsPaged(cleanQ, pageable);

        model.addAttribute("activePage", "departments");
        model.addAttribute("deptPage", deptPage);
        model.addAttribute("departments", deptPage.getContent());
        model.addAttribute("q", cleanQ);
        return "departments";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportDepartmentsCsv(@RequestParam(required = false) String q) {
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();
        List<Department> departments = deptRepo.searchDepartments(cleanQ);

        StringBuilder csv = new StringBuilder();
        csv.append("ID,Code,Department Name,Employee Count\n");
        for (Department d : departments) {
            long empCount = employeeRepo.countByDepartmentId(d.getId());
            csv.append(d.getId() != null ? d.getId() : "").append(',')
                    .append(csvEscape(d.getCode())).append(',')
                    .append(csvEscape(d.getName())).append(',')
                    .append(empCount)
                    .append('\n');
        }

        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"departments.csv\"")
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

    @PostMapping
    public String createDepartment(@ModelAttribute Department department,
            RedirectAttributes redirectAttrs) {
        department.setId(null);
        deptRepo.save(department);
        redirectAttrs.addFlashAttribute("successMessage", "Department added successfully.");
        return "redirect:/departments";
    }

    @PostMapping("/update/{id}")
    public String updateDepartment(@PathVariable Long id,
            @ModelAttribute Department formDept,
            RedirectAttributes redirectAttrs) {
        Department existing = deptRepo.findById(id).orElseThrow();
        existing.setName(formDept.getName());
        existing.setCode(formDept.getCode());
        deptRepo.save(existing);
        redirectAttrs.addFlashAttribute("successMessage", "Department updated successfully.");
        return "redirect:/departments";
    }

    @PostMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable Long id,
            RedirectAttributes redirectAttrs) {
        long assignedCount = employeeRepo.countByDepartmentId(id);
        if (assignedCount > 0) {
            redirectAttrs.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete department: " + assignedCount + " employee(s) are still assigned to it.");
            return "redirect:/departments";
        }
        deptRepo.deleteById(id);
        redirectAttrs.addFlashAttribute("successMessage", "Department deleted successfully.");
        return "redirect:/departments";
    }
}