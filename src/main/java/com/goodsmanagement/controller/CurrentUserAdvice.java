package com.goodsmanagement.controller;

import com.goodsmanagement.model.AppUser;
import com.goodsmanagement.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Exposes the signed-in {@link AppUser} to all Thymeleaf views for the sidebar profile display.
 */
@ControllerAdvice
public class CurrentUserAdvice {

    private final AppUserRepository appUserRepository;

    public CurrentUserAdvice(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @ModelAttribute("currentUser")
    public AppUser currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return appUserRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }
}
