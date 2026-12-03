package com.goodsmanagement.controller;

import com.goodsmanagement.model.AppUser;
import com.goodsmanagement.model.Customer;
import com.goodsmanagement.model.OrderDetails;
import com.goodsmanagement.repository.AppUserRepository;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.OrderDetailsRepository;
import com.goodsmanagement.repository.ProductRepository;
import com.goodsmanagement.service.CartItemRequest;
import com.goodsmanagement.service.OrderService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles customer self-registration, storefront browsing, self-checkout, and personal order history.
 */
@Controller
public class CustomerPortalController {

    private final AppUserRepository appUserRepository;
    private final CustomerRepository customerRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderDetailsRepository orderDetailsRepository;
    private final OrderService orderService;
    private final PasswordEncoder passwordEncoder;

    public CustomerPortalController(
            AppUserRepository appUserRepository,
            CustomerRepository customerRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            OrderDetailsRepository orderDetailsRepository,
            OrderService orderService,
            PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.customerRepository = customerRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderDetailsRepository = orderDetailsRepository;
        this.orderService = orderService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    @Transactional
    public String registerCustomer(
            @RequestParam String name,
            @RequestParam String mobileNumber,
            @RequestParam String email,
            @RequestParam String address,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        if (!StringUtils.hasText(name) || !StringUtils.hasText(mobileNumber)
                || !StringUtils.hasText(email) || !StringUtils.hasText(address)
                || !StringUtils.hasText(password)) {
            redirectAttributes.addFlashAttribute("error", "All fields are required.");
            return "redirect:/register";
        }

        String trimmedEmail = email.trim();
        if (appUserRepository.findByEmailIgnoreCase(trimmedEmail).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "An account with this email already exists.");
            return "redirect:/register";
        }

        AppUser user = new AppUser();
        user.setUserRole("Customer");
        user.setName(name.trim());
        user.setMobileNumber(mobileNumber.trim());
        user.setEmail(trimmedEmail);
        user.setAddress(address.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setStatus("Active");
        appUserRepository.save(user);

        customerRepository.findFirstByEmailIgnoreCase(trimmedEmail)
                .orElseGet(() -> {
                    Customer customer = new Customer();
                    customer.setName(name.trim());
                    customer.setMobileNumber(mobileNumber.trim());
                    customer.setEmail(trimmedEmail);
                    return customerRepository.save(customer);
                });

        redirectAttributes.addFlashAttribute("success", "Account created! Please sign in below.");
        return "redirect:/login";
    }

    @GetMapping("/shop")
    public String shop(Authentication authentication, Model model) {
        model.addAttribute("categories", categoryRepository.findAllByOrderByIdAsc());
        model.addAttribute("products", productRepository.findAllByOrderByIdAsc());
        model.addAttribute("customerAccount", resolveOrCreateCustomer(authentication.getName()));
        return "shop";
    }

    @PostMapping("/shop/checkout")
    public String checkout(
            Authentication authentication,
            @RequestParam(name = "productId", required = false) List<Long> productIds,
            @RequestParam(name = "quantity", required = false) List<Integer> quantities,
            RedirectAttributes redirectAttributes) {

        try {
            Customer customer = resolveOrCreateCustomer(authentication.getName());
            List<CartItemRequest> items = new ArrayList<>();
            if (productIds != null && quantities != null && productIds.size() == quantities.size()) {
                for (int i = 0; i < productIds.size(); i++) {
                    items.add(new CartItemRequest(productIds.get(i), quantities.get(i)));
                }
            }
            OrderDetails order = orderService.placeOrder(customer.getId(), items);
            redirectAttributes.addFlashAttribute("success", "Order " + order.getOrderId() + " placed! Your bill is ready.");
            redirectAttributes.addFlashAttribute("createdOrderId", order.getOrderId());
            return "redirect:/my-orders";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/shop";
        }
    }

    @GetMapping("/my-orders")
    public String myOrders(Authentication authentication, Model model) {
        Customer customer = resolveOrCreateCustomer(authentication.getName());
        model.addAttribute("customerAccount", customer);
        model.addAttribute("orders", orderDetailsRepository.findByCustomerIdOrderByIdDesc(customer.getId()));
        return "my-orders";
    }

    private Customer resolveOrCreateCustomer(String email) {
        return customerRepository.findFirstByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    AppUser user = appUserRepository.findByEmailIgnoreCase(email)
                            .orElseThrow(() -> new IllegalArgumentException("Signed-in user not found."));
                    Customer created = new Customer();
                    created.setName(user.getName());
                    created.setMobileNumber(user.getMobileNumber());
                    created.setEmail(user.getEmail());
                    return customerRepository.save(created);
                });
    }
}
