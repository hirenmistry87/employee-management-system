package com.ems.repository;

import com.ems.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    long countByStatus(String status);

    long countByDepartmentId(Long departmentId);

    @Query("""
                SELECT e FROM Employee e
                WHERE (:q IS NULL OR :q = ''
                       OR LOWER(e.empCode) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.firstName) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.email) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :q, '%')))
                  AND (:deptId IS NULL OR e.department.id = :deptId)
                  AND (:status IS NULL OR :status = '' OR e.status = :status)
                ORDER BY e.id DESC
            """)
    List<Employee> searchEmployees(@Param("q") String q,
            @Param("deptId") Long deptId,
            @Param("status") String status);

    @Query("""
                SELECT e FROM Employee e
                WHERE (:q IS NULL OR :q = ''
                       OR LOWER(e.empCode) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.firstName) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.email) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :q, '%')))
                  AND (:deptId IS NULL OR e.department.id = :deptId)
                  AND (:status IS NULL OR :status = '' OR e.status = :status)
                ORDER BY e.id DESC
            """)
    Page<Employee> searchEmployeesPaged(@Param("q") String q,
            @Param("deptId") Long deptId,
            @Param("status") String status,
            Pageable pageable);
}