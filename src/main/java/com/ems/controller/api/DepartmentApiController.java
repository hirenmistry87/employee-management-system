package com.ems.controller.api;

import com.ems.model.Department;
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
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Departments", description = "Department CRUD & search API")
public class DepartmentApiController {

    private final DepartmentRepository deptRepo;
    private final EmployeeRepository employeeRepo;

    @GetMapping
    @Operation(summary = "List departments (paginated with optional search)")
    public Page<Department> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();
        return deptRepo.searchDepartmentsPaged(cleanQ, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<Department> getById(@PathVariable Long id) {
        return deptRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new department")
    public ResponseEntity<Department> create(@RequestBody Department department) {
        department.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(deptRepo.save(department));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing department")
    public ResponseEntity<Department> update(@PathVariable Long id, @RequestBody Department formDept) {
        return deptRepo.findById(id)
                .map(existing -> {
                    existing.setCode(formDept.getCode());
                    existing.setName(formDept.getName());
                    return ResponseEntity.ok(deptRepo.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a department (blocked if employees are assigned)")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!deptRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        long assigned = employeeRepo.countByDepartmentId(id);
        if (assigned > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Cannot delete department: " + assigned + " employee(s) still assigned.");
        }
        deptRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}