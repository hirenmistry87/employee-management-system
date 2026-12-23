package com.ems.controller.api;

import com.ems.model.Employee;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee CRUD, search & filter API")
public class EmployeeApiController {

    private final EmployeeRepository employeeRepo;
    private final DepartmentRepository deptRepo;

    @GetMapping
    @Operation(summary = "List employees (paginated with search, department & status filters)")
    public Page<Employee> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();
        String cleanStatus = (status == null || status.isBlank()) ? null : status.trim();
        return employeeRepo.searchEmployeesPaged(cleanQ, departmentId, cleanStatus, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return employeeRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new employee")
    public ResponseEntity<?> create(@RequestBody Employee employee, @RequestParam Long departmentId) {
        return deptRepo.findById(departmentId)
                .<ResponseEntity<?>>map(dept -> {
                    employee.setId(null);
                    employee.setDepartment(dept);
                    return ResponseEntity.status(HttpStatus.CREATED).body(employeeRepo.save(employee));
                })
                .orElse(ResponseEntity.badRequest().body("Invalid departmentId: " + departmentId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing employee")
    public ResponseEntity<?> update(@PathVariable Long id,
            @RequestBody Employee formEmp,
            @RequestParam Long departmentId) {
        return employeeRepo.findById(id)
                .<ResponseEntity<?>>map(existing -> deptRepo.findById(departmentId)
                        .<ResponseEntity<?>>map(dept -> {
                            existing.setEmpCode(formEmp.getEmpCode());
                            existing.setFirstName(formEmp.getFirstName());
                            existing.setLastName(formEmp.getLastName());
                            existing.setEmail(formEmp.getEmail());
                            existing.setPhone(formEmp.getPhone());
                            existing.setJobTitle(formEmp.getJobTitle());
                            existing.setSalary(formEmp.getSalary());
                            existing.setStatus(formEmp.getStatus());
                            existing.setDepartment(dept);
                            return ResponseEntity.ok(employeeRepo.save(existing));
                        })
                        .orElse(ResponseEntity.badRequest().body("Invalid departmentId: " + departmentId)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!employeeRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        employeeRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}