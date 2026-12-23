package com.ems.repository;

import com.ems.model.AppUser;
import com.ems.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    @Query("""
                SELECT u FROM AppUser u
                WHERE (:q IS NULL OR :q = ''
                       OR LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
                  AND (:role IS NULL OR u.role = :role)
                ORDER BY u.id DESC
            """)
    Page<AppUser> searchUsersPaged(@Param("q") String q,
            @Param("role") Role role,
            Pageable pageable);
}