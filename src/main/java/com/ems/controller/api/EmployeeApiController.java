package com.ems.controller.api;

import com.ems.model.Employee;
import com.ems.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee CRUD, search & filter API")
public class EmployeeApiController {

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "List employees (paginated with search, department & status filters)")
    public Page<Employee> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return employeeService.searchPaged(q, departmentId, status, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new employee")
    public ResponseEntity<Employee> create(@RequestBody Employee employee, @RequestParam Long departmentId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(employee, departmentId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing employee")
    public ResponseEntity<Employee> update(@PathVariable Long id,
            @RequestBody Employee formEmp,
            @RequestParam Long departmentId) {
        return ResponseEntity.ok(employeeService.update(id, formEmp, departmentId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}