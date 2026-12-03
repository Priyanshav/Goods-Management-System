package com.goodsmanagement.config;

import com.goodsmanagement.model.AppUser;
import com.goodsmanagement.model.Category;
import com.goodsmanagement.model.Customer;
import com.goodsmanagement.model.Product;
import com.goodsmanagement.repository.AppUserRepository;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.ProductRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Initializes the default SuperAdmin account and starter catalog/customer data on startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private record CategorySeed(String name, String imageUrl) {}
    private record ProductSeed(String name, int quantity, int price, String description, String categoryName, String imageUrl) {}
    private record CustomerSeed(String name, String mobileNumber, String email) {}

    private static final List<CategorySeed> CATEGORY_SEEDS = List.of(
            new CategorySeed("Electronics", "/images/catalog/electronics.jpg"),
            new CategorySeed("Office Supplies", "/images/catalog/office-supplies.svg"),
            new CategorySeed("Home & Kitchen", "/images/catalog/home-kitchen.svg"),
            new CategorySeed("Networking & Accessories", "/images/catalog/networking.svg"),
            new CategorySeed("Packaging & Shipping", "/images/catalog/packaging.svg")
    );

    private static final List<ProductSeed> PRODUCT_SEEDS = List.of(
            new ProductSeed("Aluminum Laptop Stand", 25, 1499, "Ergonomic adjustable laptop stand", "Electronics", "/images/catalog/laptop-stand.svg"),
            new ProductSeed("Wireless Optical Mouse", 40, 799, "2.4GHz silent wireless mouse", "Electronics", "/images/catalog/wireless-mouse.svg"),
            new ProductSeed("Mechanical Keyboard RGB", 18, 3299, "Tactile hot-swappable mechanical keyboard", "Electronics", "/images/catalog/mechanical-keyboard.svg"),
            new ProductSeed("Hardcover Ledger Book", 60, 250, "200-page A4 inventory register", "Office Supplies", "/images/catalog/ledger-book.jpg"),
            new ProductSeed("Executive Gel Pen Set", 85, 349, "Smooth 0.5mm archival ink pens (Pack of 6)", "Office Supplies", "/images/catalog/gel-pen-set.svg"),
            new ProductSeed("Stainless Vacuum Flask", 32, 899, "1L insulated double-wall steel bottle", "Home & Kitchen", "/images/catalog/vacuum-flask.svg"),
            new ProductSeed("Electric Kettle 1.5L", 14, 1650, "Auto shut-off stainless steel kettle", "Home & Kitchen", "/images/catalog/electric-kettle.svg"),
            new ProductSeed("USB-C 7-in-1 Hub", 28, 1899, "4K HDMI, Gigabit Ethernet & PD charging dock", "Networking & Accessories", "/images/catalog/usbc-hub.svg"),
            new ProductSeed("Dual-Band Wi-Fi Router", 12, 2499, "AC1200 high-gain 4-antenna wireless router", "Networking & Accessories", "/images/catalog/wifi-router.svg"),
            new ProductSeed("Heavy-Duty Packing Tape", 75, 420, "48mm clear acrylic carton tape (Pack of 6)", "Packaging & Shipping", "/images/catalog/packing-tape.svg")
    );

    private static final List<CustomerSeed> CUSTOMER_SEEDS = List.of(
            new CustomerSeed("Walk-in Retail Customer", "9876543210", "customer@example.com"),
            new CustomerSeed("Priya Verma", "9811223344", "priya.verma@example.com"),
            new CustomerSeed("Rohan Mehta", "9822334455", "rohan.mehta@example.com"),
            new CustomerSeed("Neha Kapoor", "9833445566", "neha.kapoor@example.com"),
            new CustomerSeed("Vikram Enterprises", "9844556677", "orders@vikramenterprises.com")
    );

    private final AppUserRepository appUserRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.superadmin.name:Priyanshav}")
    private String adminName;

    @Value("${app.seed.superadmin.email:admin@goodsmanagement.com}")
    private String adminEmail;

    @Value("${app.seed.superadmin.password:manager}")
    private String adminPassword;

    @Value("${app.seed.superadmin.mobile:1234567890}")
    private String adminMobile;

    @Value("${app.seed.superadmin.address:India}")
    private String adminAddress;

    @Value("${app.seed.sample-data:true}")
    private boolean seedSampleData;

    public DataInitializer(
            AppUserRepository appUserRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (appUserRepository.findByUserRoleOrderByIdAsc("SuperAdmin").isEmpty()
                && appUserRepository.findByEmailIgnoreCase(adminEmail).isEmpty()) {
            AppUser superAdmin = new AppUser();
            superAdmin.setUserRole("SuperAdmin");
            superAdmin.setName(adminName);
            superAdmin.setMobileNumber(adminMobile);
            superAdmin.setEmail(adminEmail);
            superAdmin.setPassword(passwordEncoder.encode(adminPassword));
            superAdmin.setAddress(adminAddress);
            superAdmin.setStatus("Active");
            appUserRepository.save(superAdmin);
        }

        if (seedSampleData) {
            seedStarterCatalogAndCustomers();
            if (appUserRepository.findByUserRoleOrderByIdAsc("Customer").isEmpty()
                    && appUserRepository.findByEmailIgnoreCase("customer@example.com").isEmpty()) {
                AppUser demoCustomer = new AppUser();
                demoCustomer.setUserRole("Customer");
                demoCustomer.setName("Walk-in Retail Customer");
                demoCustomer.setMobileNumber("9876543210");
                demoCustomer.setEmail("customer@example.com");
                demoCustomer.setPassword(passwordEncoder.encode("customer123"));
                demoCustomer.setAddress("India");
                demoCustomer.setStatus("Active");
                appUserRepository.save(demoCustomer);
            }
        }
    }

    private void seedStarterCatalogAndCustomers() {
        Map<String, Category> existingCategories = categoryRepository.findAllByOrderByIdAsc().stream()
                .collect(Collectors.toMap(c -> c.getName().toLowerCase(), Function.identity(), (a, b) -> a));

        for (CategorySeed seed : CATEGORY_SEEDS) {
            Category cat = existingCategories.get(seed.name().toLowerCase());
            if (cat == null) {
                cat = new Category();
                cat.setName(seed.name());
                cat.setImageUrl(seed.imageUrl());
                cat = categoryRepository.save(cat);
                existingCategories.put(cat.getName().toLowerCase(), cat);
            } else if (cat.getDisplayImageUrl() == null) {
                cat.setImageUrl(seed.imageUrl());
                categoryRepository.save(cat);
            }
        }

        Map<String, Product> existingProducts = productRepository.findAllByOrderByIdAsc().stream()
                .collect(Collectors.toMap(p -> p.getName().toLowerCase(), Function.identity(), (a, b) -> a));

        for (ProductSeed seed : PRODUCT_SEEDS) {
            Product prod = existingProducts.get(seed.name().toLowerCase());
            if (prod == null) {
                Category cat = existingCategories.get(seed.categoryName().toLowerCase());
                if (cat != null) {
                    prod = new Product();
                    prod.setName(seed.name());
                    prod.setQuantity(seed.quantity());
                    prod.setPrice(seed.price());
                    prod.setDescription(seed.description());
                    prod.setCategory(cat);
                    prod.setImageUrl(seed.imageUrl());
                    productRepository.save(prod);
                }
            } else if (prod.getDisplayImageUrl() == null) {
                prod.setImageUrl(seed.imageUrl());
                productRepository.save(prod);
            }
        }

        Map<String, Customer> existingCustomers = customerRepository.findAllByOrderByIdAsc().stream()
                .collect(Collectors.toMap(c -> c.getEmail().toLowerCase(), Function.identity(), (a, b) -> a));

        for (CustomerSeed seed : CUSTOMER_SEEDS) {
            if (!existingCustomers.containsKey(seed.email().toLowerCase())) {
                Customer customer = new Customer();
                customer.setName(seed.name());
                customer.setMobileNumber(seed.mobileNumber());
                customer.setEmail(seed.email());
                customerRepository.save(customer);
            }
        }
    }
}
