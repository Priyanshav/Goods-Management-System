package com.goodsmanagement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.goodsmanagement.model.Category;
import com.goodsmanagement.model.Customer;
import com.goodsmanagement.model.OrderDetails;
import com.goodsmanagement.model.Product;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.ProductRepository;
import com.goodsmanagement.service.CartItemRequest;
import com.goodsmanagement.service.OrderService;
import com.goodsmanagement.service.PdfBillService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class GoodsManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PdfBillService pdfBillService;

    @Test
    void healthEndpointIsPublicAndUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void securityEnforcesAuthenticationAndSuperAdminRole() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/users").with(user("staff@example.com").roles("ADMIN")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/products").with(user("staff@example.com").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users").with(user("admin@goodsmanagement.com").roles("SUPERADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void placeOrderDeductsStockAndGeneratesPdfInvoice() throws Exception {
        Category cat = new Category();
        cat.setName("Hardware");
        cat = categoryRepository.save(cat);

        Product product = new Product();
        product.setName("Barcode Scanner");
        product.setQuantity(10);
        product.setPrice(500);
        product.setDescription("USB 2D scanner");
        product.setCategory(cat);
        product = productRepository.save(product);

        Customer customer = new Customer();
        customer.setName("Acme Store");
        customer.setMobileNumber("9988776655");
        customer.setEmail("acme@example.com");
        customer = customerRepository.save(customer);

        OrderDetails order = orderService.placeOrder(
                customer.getId(),
                List.of(new CartItemRequest(product.getId(), 3)));

        assertThat(order.getOrderId()).startsWith("Bill-");
        assertThat(order.getTotalPaid()).isEqualTo(1500);
        assertThat(order.getItems()).hasSize(1);

        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertThat(updated.getQuantity()).isEqualTo(7);

        byte[] pdf = pdfBillService.generateOrderBillPdf(order);
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");

        mockMvc.perform(get("/orders/" + order.getOrderId() + "/pdf")
                        .with(user("admin@goodsmanagement.com").roles("SUPERADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "inline; filename=\"" + order.getOrderId() + ".pdf\""));
    }

    @Test
    void placeOrderRejectsInsufficientStock() {
        Category cat = new Category();
        cat.setName("Packaging");
        cat = categoryRepository.save(cat);

        Product product = new Product();
        product.setName("Shipping Box");
        product.setQuantity(2);
        product.setPrice(50);
        product.setDescription("Corrugated box");
        product.setCategory(cat);
        product = productRepository.save(product);

        Customer customer = new Customer();
        customer.setName("Retail Buyer");
        customer.setMobileNumber("9123456789");
        customer.setEmail("buyer@example.com");
        customer = customerRepository.save(customer);

        Long customerId = customer.getId();
        Long productId = product.getId();

        assertThatThrownBy(() -> orderService.placeOrder(customerId, List.of(new CartItemRequest(productId, 5))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("out of stock");

        assertThat(productRepository.findById(productId).orElseThrow().getQuantity()).isEqualTo(2);
    }
}
