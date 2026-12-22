package com.ems.controller;

import com.ems.model.Department;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentRepository deptRepo;
    private final EmployeeRepository employeeRepo;

    @GetMapping
    public String listDepartments(Model model) {
        model.addAttribute("activePage", "departments");
        model.addAttribute("departments", deptRepo.findAll());
        return "departments";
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