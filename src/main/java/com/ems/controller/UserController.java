package com.ems.controller;

import com.ems.model.AppUser;
import com.ems.model.Role;
import com.ems.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final AppUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public String listUsers(@RequestParam(required = false) String q,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();

        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;
        Pageable pageable = PageRequest.of(safePage, safeSize);

        Page<AppUser> userPage = userRepo.searchUsersPaged(cleanQ, role, pageable);

        model.addAttribute("activePage", "users");
        model.addAttribute("userPage", userPage);
        model.addAttribute("users", userPage.getContent());
        model.addAttribute("roles", Role.values());
        model.addAttribute("q", cleanQ);
        model.addAttribute("selectedRole", role);
        return "users";
    }

    @PostMapping
    public String createUser(@RequestParam String username,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam Role role,
            @RequestParam(defaultValue = "false") boolean enabled,
            RedirectAttributes redirectAttrs) {
        if (userRepo.existsByUsername(username.trim())) {
            redirectAttrs.addFlashAttribute("errorMessage", "Username '" + username + "' already exists.");
            return "redirect:/users";
        }
        if (userRepo.existsByEmail(email.trim())) {
            redirectAttrs.addFlashAttribute("errorMessage", "Email '" + email + "' is already in use.");
            return "redirect:/users";
        }
        AppUser user = new AppUser();
        user.setUsername(username.trim());
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEnabled(enabled);
        userRepo.save(user);
        redirectAttrs.addFlashAttribute("successMessage", "User created successfully.");
        return "redirect:/users";
    }

    @PostMapping("/update/{id}")
    public String updateUser(@PathVariable Long id,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam Role role,
            @RequestParam(defaultValue = "false") boolean enabled,
            RedirectAttributes redirectAttrs) {
        AppUser existing = userRepo.findById(id).orElseThrow();
        existing.setFullName(fullName.trim());
        existing.setEmail(email.trim());
        existing.setRole(role);
        existing.setEnabled(enabled);
        if (password != null && !password.isBlank()) {
            existing.setPassword(passwordEncoder.encode(password));
        }
        userRepo.save(existing);
        redirectAttrs.addFlashAttribute("successMessage", "User updated successfully.");
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttrs) {
        AppUser target = userRepo.findById(id).orElseThrow();
        if (target.getUsername().equals(authentication.getName())) {
            redirectAttrs.addFlashAttribute("errorMessage", "You cannot delete your own logged-in account.");
            return "redirect:/users";
        }
        userRepo.deleteById(id);
        redirectAttrs.addFlashAttribute("successMessage", "User deleted successfully.");
        return "redirect:/users";
    }
}