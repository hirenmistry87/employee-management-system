package com.ems.controller;

import com.ems.model.Employee;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String listEmployees(Model model) {
        model.addAttribute("activePage", "employees");
        model.addAttribute("employees", employeeRepo.findAll());
        model.addAttribute("departments", deptRepo.findAll());
        model.addAttribute("employee", new Employee());
        return "employees";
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