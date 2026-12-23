package com.ems.service;

import com.ems.model.Department;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository deptRepo;
    private final EmployeeRepository employeeRepo;

    public Page<Department> searchPaged(String q, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;
        Pageable pageable = PageRequest.of(safePage, safeSize);
        return deptRepo.searchDepartmentsPaged(clean(q), pageable);
    }

    public List<Department> searchAll(String q) {
        return deptRepo.searchDepartments(clean(q));
    }

    public List<Department> findAll() {
        return deptRepo.findAll();
    }

    public long countAll() {
        return deptRepo.count();
    }

    public long countEmployees(Long departmentId) {
        return employeeRepo.countByDepartmentId(departmentId);
    }

    public Department getById(Long id) {
        return deptRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found: " + id));
    }

    @Transactional
    public Department create(Department department) {
        department.setId(null);
        return deptRepo.save(department);
    }

    @Transactional
    public Department update(Long id, Department formDept) {
        Department existing = getById(id);
        existing.setCode(formDept.getCode());
        existing.setName(formDept.getName());
        return deptRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!deptRepo.existsById(id)) {
            throw new IllegalArgumentException("Department not found: " + id);
        }
        long assignedCount = employeeRepo.countByDepartmentId(id);
        if (assignedCount > 0) {
            throw new IllegalStateException(
                    "Cannot delete department: " + assignedCount + " employee(s) are still assigned to it.");
        }
        deptRepo.deleteById(id);
    }

    private String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}