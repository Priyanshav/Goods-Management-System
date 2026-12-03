package com.goodsmanagement.controller;

import com.goodsmanagement.repository.AppUserRepository;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.OrderDetailsRepository;
import com.goodsmanagement.repository.ProductRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the login page and main dashboard.
 */
@Controller
public class AuthAndDashboardController {

    private final AppUserRepository appUserRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderDetailsRepository orderDetailsRepository;

    public AuthAndDashboardController(
            AppUserRepository appUserRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            OrderDetailsRepository orderDetailsRepository) {
        this.appUserRepository = appUserRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderDetailsRepository = orderDetailsRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(Authentication authentication, Model model) {
        appUserRepository.findByEmailIgnoreCase(authentication.getName())
                .ifPresent(user -> model.addAttribute("currentUser", user));

        model.addAttribute("userCount", appUserRepository.findByUserRoleOrderByIdAsc("Admin").size());
        model.addAttribute("categoryCount", categoryRepository.count());
        model.addAttribute("productCount", productRepository.count());
        model.addAttribute("customerCount", customerRepository.count());
        model.addAttribute("orderCount", orderDetailsRepository.count());
        return "dashboard";
    }
}
