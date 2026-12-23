package com.ems.service;

import com.ems.model.Department;
import com.ems.model.Employee;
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
public class EmployeeService {

    private final EmployeeRepository employeeRepo;
    private final DepartmentRepository deptRepo;

    public Page<Employee> searchPaged(String q, Long departmentId, String status, int page, int size) {
        String cleanQ = clean(q);
        String cleanStatus = clean(status);
        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;
        Pageable pageable = PageRequest.of(safePage, safeSize);
        return employeeRepo.searchEmployeesPaged(cleanQ, departmentId, cleanStatus, pageable);
    }

    public List<Employee> searchAll(String q, Long departmentId, String status) {
        return employeeRepo.searchEmployees(clean(q), departmentId, clean(status));
    }

    public Employee getById(Long id) {
        return employeeRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + id));
    }

    @Transactional
    public Employee create(Employee employee, Long departmentId) {
        Department dept = deptRepo.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid departmentId: " + departmentId));
        employee.setId(null);
        employee.setDepartment(dept);
        return employeeRepo.save(employee);
    }

    @Transactional
    public Employee update(Long id, Employee formEmp, Long departmentId) {
        Employee existing = getById(id);
        Department dept = deptRepo.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid departmentId: " + departmentId));

        existing.setEmpCode(formEmp.getEmpCode());
        existing.setFirstName(formEmp.getFirstName());
        existing.setLastName(formEmp.getLastName());
        existing.setEmail(formEmp.getEmail());
        existing.setPhone(formEmp.getPhone());
        existing.setJobTitle(formEmp.getJobTitle());
        existing.setSalary(formEmp.getSalary());
        existing.setStatus(formEmp.getStatus());
        existing.setDepartment(dept);
        return employeeRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!employeeRepo.existsById(id)) {
            throw new IllegalArgumentException("Employee not found: " + id);
        }
        employeeRepo.deleteById(id);
    }

    public long countAll() {
        return employeeRepo.count();
    }

    public long countByStatus(String status) {
        return employeeRepo.countByStatus(status);
    }

    public List<Employee> findAll() {
        return employeeRepo.findAll();
    }

    private String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}