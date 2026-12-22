package com.ems.controller;

import com.ems.model.Employee;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
                               @RequestParam Long departmentId) {
        employee.setDepartment(deptRepo.findById(departmentId).orElseThrow());
        employeeRepo.save(employee);
        return "redirect:/employees";
    }

    @PostMapping("/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        employeeRepo.deleteById(id);
        return "redirect:/employees";
    }
}
