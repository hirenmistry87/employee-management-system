package com.ems.controller;

import com.ems.model.Department;
import com.ems.service.DepartmentService;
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
@RequestMapping("/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    public String listDepartments(@RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<Department> deptPage = departmentService.searchPaged(q, page, size);

        model.addAttribute("activePage", "departments");
        model.addAttribute("deptPage", deptPage);
        model.addAttribute("departments", deptPage.getContent());
        model.addAttribute("q", (q == null || q.isBlank()) ? null : q.trim());
        return "departments";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportDepartmentsCsv(@RequestParam(required = false) String q) {
        List<Department> departments = departmentService.searchAll(q);

        StringBuilder csv = new StringBuilder();
        csv.append("ID,Code,Department Name,Employee Count\n");
        for (Department d : departments) {
            csv.append(d.getId() != null ? d.getId() : "").append(',')
                    .append(csvEscape(d.getCode())).append(',')
                    .append(csvEscape(d.getName())).append(',')
                    .append(departmentService.countEmployees(d.getId()))
                    .append('\n');
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"departments.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping
    public String createDepartment(@ModelAttribute Department department,
            RedirectAttributes redirectAttrs) {
        departmentService.create(department);
        redirectAttrs.addFlashAttribute("successMessage", "Department added successfully.");
        return "redirect:/departments";
    }

    @PostMapping("/update/{id}")
    public String updateDepartment(@PathVariable Long id,
            @ModelAttribute Department formDept,
            RedirectAttributes redirectAttrs) {
        departmentService.update(id, formDept);
        redirectAttrs.addFlashAttribute("successMessage", "Department updated successfully.");
        return "redirect:/departments";
    }

    @PostMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable Long id,
            RedirectAttributes redirectAttrs) {
        try {
            departmentService.delete(id);
            redirectAttrs.addFlashAttribute("successMessage", "Department deleted successfully.");
        } catch (IllegalStateException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/departments";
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