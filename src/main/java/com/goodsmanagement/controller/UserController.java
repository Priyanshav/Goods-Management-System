package com.goodsmanagement.controller;

import com.goodsmanagement.model.AppUser;
import com.goodsmanagement.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * SuperAdmin-only user management controller (mirrors ManageUser).
 */
@Controller
@RequestMapping("/users")
public class UserController {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String listUsers(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("users", appUserRepository.findByUserRoleOrderByIdAsc("Admin"));
        AppUser formUser = editId != null
                ? appUserRepository.findById(editId).orElse(new AppUser())
                : new AppUser();
        model.addAttribute("formUser", formUser);
        model.addAttribute("isEdit", formUser.getId() != null);
        return "users";
    }

    @PostMapping
    public String saveOrUpdateUser(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam String mobileNumber,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam String address,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        if (!StringUtils.hasText(name) || !StringUtils.hasText(mobileNumber)
                || !StringUtils.hasText(email) || !StringUtils.hasText(address)
                || !StringUtils.hasText(status)) {
            redirectAttributes.addFlashAttribute("error", "All fields are required.");
            return "redirect:/users" + (id != null ? "?editId=" + id : "");
        }

        if (id == null) {
            if (!StringUtils.hasText(password)) {
                redirectAttributes.addFlashAttribute("error", "Password is required for a new user.");
                return "redirect:/users";
            }
            if (appUserRepository.findByEmailIgnoreCase(email.trim()).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "A user with this email already exists.");
                return "redirect:/users";
            }
            AppUser user = new AppUser();
            user.setUserRole("Admin");
            user.setName(name.trim());
            user.setMobileNumber(mobileNumber.trim());
            user.setEmail(email.trim());
            user.setPassword(passwordEncoder.encode(password));
            user.setAddress(address.trim());
            user.setStatus(status);
            appUserRepository.save(user);
            redirectAttributes.addFlashAttribute("success", "User added successfully.");
        } else {
            AppUser existing = appUserRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("User not found."));
            appUserRepository.findByEmailIgnoreCase(email.trim())
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new IllegalArgumentException("Another user already uses that email.");
                    });
            existing.setName(name.trim());
            existing.setMobileNumber(mobileNumber.trim());
            existing.setEmail(email.trim());
            existing.setAddress(address.trim());
            existing.setStatus(status);
            if (StringUtils.hasText(password)) {
                existing.setPassword(passwordEncoder.encode(password));
            }
            appUserRepository.save(existing);
            redirectAttributes.addFlashAttribute("success", "User updated successfully.");
        }

        return "redirect:/users";
    }
}
