package com.goodsmanagement.controller;

import com.goodsmanagement.model.OrderDetails;
import com.goodsmanagement.model.Product;
import com.goodsmanagement.repository.AppUserRepository;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.OrderDetailsRepository;
import com.goodsmanagement.repository.ProductRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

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

    @GetMapping("/favicon.ico")
    @ResponseBody
    public ResponseEntity<Void> favicon() {
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        List<OrderDetails> allOrders = orderDetailsRepository.findAllByOrderByIdDesc();
        List<Product> allProducts = productRepository.findAllByOrderByIdAsc();
        int totalRevenue = allOrders.stream()
                .mapToInt(o -> o.getTotalPaid() != null ? o.getTotalPaid() : 0)
                .sum();

        model.addAttribute("userCount", appUserRepository.findByUserRoleOrderByIdAsc("Admin").size());
        model.addAttribute("categoryCount", categoryRepository.count());
        model.addAttribute("productCount", allProducts.size());
        model.addAttribute("customerCount", customerRepository.count());
        model.addAttribute("orderCount", allOrders.size());
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("recentOrders", allOrders.stream().limit(5).toList());
        model.addAttribute("inventorySnapshot", allProducts.stream().limit(6).toList());
        return "dashboard";
    }
}
