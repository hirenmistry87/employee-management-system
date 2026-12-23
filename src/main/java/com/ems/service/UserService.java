package com.ems.service;

import com.ems.model.AppUser;
import com.ems.model.Role;
import com.ems.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public Page<AppUser> searchPaged(String q, Role role, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;
        Pageable pageable = PageRequest.of(safePage, safeSize);
        return userRepo.searchUsersPaged(clean(q), role, pageable);
    }

    public AppUser getById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    @Transactional
    public AppUser create(String username, String fullName, String email,
            String rawPassword, Role role, boolean enabled) {
        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        if (userRepo.existsByUsername(cleanUsername)) {
            throw new IllegalStateException("Username '" + cleanUsername + "' already exists.");
        }
        if (userRepo.existsByEmail(cleanEmail)) {
            throw new IllegalStateException("Email '" + cleanEmail + "' is already in use.");
        }

        AppUser user = new AppUser();
        user.setUsername(cleanUsername);
        user.setFullName(fullName.trim());
        user.setEmail(cleanEmail);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(enabled);
        return userRepo.save(user);
    }

    @Transactional
    public AppUser update(Long id, String fullName, String email,
            String rawPassword, Role role, boolean enabled) {
        AppUser existing = getById(id);
        existing.setFullName(fullName.trim());
        existing.setEmail(email.trim());
        existing.setRole(role);
        existing.setEnabled(enabled);
        if (rawPassword != null && !rawPassword.isBlank()) {
            existing.setPassword(passwordEncoder.encode(rawPassword));
        }
        return userRepo.save(existing);
    }

    @Transactional
    public void delete(Long id, String currentUsername) {
        AppUser target = getById(id);
        if (target.getUsername().equals(currentUsername)) {
            throw new IllegalStateException("You cannot delete your own logged-in account.");
        }
        userRepo.deleteById(id);
    }

    private String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}