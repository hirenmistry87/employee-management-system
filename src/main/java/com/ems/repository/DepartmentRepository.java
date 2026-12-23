package com.ems.repository;

import com.ems.model.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    @Query("""
                SELECT d FROM Department d
                WHERE (:q IS NULL OR :q = ''
                       OR LOWER(d.code) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%')))
                ORDER BY d.id DESC
            """)
    List<Department> searchDepartments(@Param("q") String q);

    @Query("""
                SELECT d FROM Department d
                WHERE (:q IS NULL OR :q = ''
                       OR LOWER(d.code) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%')))
                ORDER BY d.id DESC
            """)
    Page<Department> searchDepartmentsPaged(@Param("q") String q, Pageable pageable);
}