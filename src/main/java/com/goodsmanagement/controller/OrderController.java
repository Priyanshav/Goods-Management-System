package com.goodsmanagement.controller;

import com.goodsmanagement.model.OrderDetails;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.OrderDetailsRepository;
import com.goodsmanagement.repository.ProductRepository;
import com.goodsmanagement.service.CartItemRequest;
import com.goodsmanagement.service.OrderService;
import com.goodsmanagement.service.PdfBillService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Order placement, order history, and PDF invoice download controller
 * (mirrors ManageOrder and ViewOrders).
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private final CategoryRepository categoryRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderDetailsRepository orderDetailsRepository;
    private final OrderService orderService;
    private final PdfBillService pdfBillService;

    public OrderController(
            CategoryRepository categoryRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            OrderDetailsRepository orderDetailsRepository,
            OrderService orderService,
            PdfBillService pdfBillService) {
        this.categoryRepository = categoryRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderDetailsRepository = orderDetailsRepository;
        this.orderService = orderService;
        this.pdfBillService = pdfBillService;
    }

    @GetMapping("/new")
    public String newOrderForm(Model model) {
        model.addAttribute("categories", categoryRepository.findAllByOrderByIdAsc());
        model.addAttribute("customers", customerRepository.findAllByOrderByIdAsc());
        model.addAttribute("products", productRepository.findAllByOrderByIdAsc());
        return "order-new";
    }

    @PostMapping("/new")
    public String placeOrder(
            @RequestParam(required = false) Long customerId,
            @RequestParam(name = "productId", required = false) List<Long> productIds,
            @RequestParam(name = "quantity", required = false) List<Integer> quantities,
            RedirectAttributes redirectAttributes) {

        try {
            List<CartItemRequest> items = new ArrayList<>();
            if (productIds != null && quantities != null && productIds.size() == quantities.size()) {
                for (int i = 0; i < productIds.size(); i++) {
                    items.add(new CartItemRequest(productIds.get(i), quantities.get(i)));
                }
            }
            OrderDetails order = orderService.placeOrder(customerId, items);
            redirectAttributes.addFlashAttribute("success", "Order " + order.getOrderId() + " placed successfully!");
            redirectAttributes.addFlashAttribute("createdOrderId", order.getOrderId());
            return "redirect:/orders";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/orders/new";
        }
    }

    @GetMapping
    public String listOrders(@RequestParam(required = false) Long customerId, Model model) {
        model.addAttribute("customers", customerRepository.findAllByOrderByIdAsc());
        model.addAttribute("selectedCustomerId", customerId);
        List<OrderDetails> orders = customerId != null
                ? orderDetailsRepository.findByCustomerIdOrderByIdDesc(customerId)
                : orderDetailsRepository.findAllByOrderByIdDesc();
        model.addAttribute("orders", orders);
        return "orders";
    }

    @GetMapping("/{orderId}/pdf")
    public ResponseEntity<byte[]> downloadOrderPdf(@PathVariable String orderId, Authentication authentication) {
        OrderDetails order = orderDetailsRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        boolean isStaff = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPERADMIN".equals(a.getAuthority()) || "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isStaff && !order.getCustomer().getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new AccessDeniedException("You can only view invoices for your own orders.");
        }

        byte[] pdfBytes = pdfBillService.generateOrderBillPdf(order);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename(order.getOrderId() + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
}
