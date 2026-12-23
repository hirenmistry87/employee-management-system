package com.ems.controller;

import com.ems.model.AppUser;
import com.ems.model.Role;
import com.ems.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public String listUsers(@RequestParam(required = false) String q,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<AppUser> userPage = userService.searchPaged(q, role, page, size);

        model.addAttribute("activePage", "users");
        model.addAttribute("userPage", userPage);
        model.addAttribute("users", userPage.getContent());
        model.addAttribute("roles", Role.values());
        model.addAttribute("q", (q == null || q.isBlank()) ? null : q.trim());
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
        try {
            userService.create(username, fullName, email, password, role, enabled);
            redirectAttrs.addFlashAttribute("successMessage", "User created successfully.");
        } catch (IllegalStateException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
        }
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
        userService.update(id, fullName, email, password, role, enabled);
        redirectAttrs.addFlashAttribute("successMessage", "User updated successfully.");
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttrs) {
        try {
            userService.delete(id, authentication.getName());
            redirectAttrs.addFlashAttribute("successMessage", "User deleted successfully.");
        } catch (IllegalStateException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/users";
    }
}