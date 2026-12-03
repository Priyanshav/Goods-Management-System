package com.goodsmanagement.config;

import com.goodsmanagement.model.AppUser;
import com.goodsmanagement.model.Category;
import com.goodsmanagement.model.Customer;
import com.goodsmanagement.model.Product;
import com.goodsmanagement.repository.AppUserRepository;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.ProductRepository;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Initializes the default SuperAdmin account and optional starter inventory data on first startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Map<String, String> STARTER_CATEGORY_IMAGES = Map.of(
            "Electronics", "/images/catalog/electronics.jpg",
            "Office Supplies", "/images/catalog/office-supplies.svg");

    private static final Map<String, String> STARTER_PRODUCT_IMAGES = Map.of(
            "Aluminum Laptop Stand", "/images/catalog/laptop-stand.svg",
            "Wireless Optical Mouse", "/images/catalog/wireless-mouse.svg",
            "Hardcover Ledger Book", "/images/catalog/ledger-book.jpg");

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

        if (seedSampleData && categoryRepository.count() == 0 && productRepository.count() == 0 && customerRepository.count() == 0) {
            Category electronics = new Category();
            electronics.setName("Electronics");
            electronics.setImageUrl(STARTER_CATEGORY_IMAGES.get("Electronics"));
            electronics = categoryRepository.save(electronics);

            Category stationery = new Category();
            stationery.setName("Office Supplies");
            stationery.setImageUrl(STARTER_CATEGORY_IMAGES.get("Office Supplies"));
            stationery = categoryRepository.save(stationery);

            Product laptopStand = new Product();
            laptopStand.setName("Aluminum Laptop Stand");
            laptopStand.setQuantity(25);
            laptopStand.setPrice(1499);
            laptopStand.setDescription("Ergonomic adjustable laptop stand");
            laptopStand.setCategory(electronics);
            laptopStand.setImageUrl(STARTER_PRODUCT_IMAGES.get("Aluminum Laptop Stand"));
            productRepository.save(laptopStand);

            Product wirelessMouse = new Product();
            wirelessMouse.setName("Wireless Optical Mouse");
            wirelessMouse.setQuantity(40);
            wirelessMouse.setPrice(799);
            wirelessMouse.setDescription("2.4GHz silent wireless mouse");
            wirelessMouse.setCategory(electronics);
            wirelessMouse.setImageUrl(STARTER_PRODUCT_IMAGES.get("Wireless Optical Mouse"));
            productRepository.save(wirelessMouse);

            Product notebook = new Product();
            notebook.setName("Hardcover Ledger Book");
            notebook.setQuantity(60);
            notebook.setPrice(250);
            notebook.setDescription("200-page A4 inventory register");
            notebook.setCategory(stationery);
            notebook.setImageUrl(STARTER_PRODUCT_IMAGES.get("Hardcover Ledger Book"));
            productRepository.save(notebook);

            Customer sampleCustomer = new Customer();
            sampleCustomer.setName("Walk-in Retail Customer");
            sampleCustomer.setMobileNumber("9876543210");
            sampleCustomer.setEmail("customer@example.com");
            customerRepository.save(sampleCustomer);
        } else if (seedSampleData) {
            backfillStarterImages();
        }
    }

    private void backfillStarterImages() {
        categoryRepository.findAllByOrderByIdAsc().forEach(cat -> {
            if (cat.getDisplayImageUrl() == null && STARTER_CATEGORY_IMAGES.containsKey(cat.getName())) {
                cat.setImageUrl(STARTER_CATEGORY_IMAGES.get(cat.getName()));
                categoryRepository.save(cat);
            }
        });
        productRepository.findAllByOrderByIdAsc().forEach(prod -> {
            if (prod.getDisplayImageUrl() == null && STARTER_PRODUCT_IMAGES.containsKey(prod.getName())) {
                prod.setImageUrl(STARTER_PRODUCT_IMAGES.get(prod.getName()));
                productRepository.save(prod);
            }
        });
    }
}
