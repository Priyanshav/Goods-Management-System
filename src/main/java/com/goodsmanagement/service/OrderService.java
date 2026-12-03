package com.goodsmanagement.service;

import com.goodsmanagement.model.Customer;
import com.goodsmanagement.model.OrderDetails;
import com.goodsmanagement.model.OrderItem;
import com.goodsmanagement.model.Product;
import com.goodsmanagement.repository.CustomerRepository;
import com.goodsmanagement.repository.OrderDetailsRepository;
import com.goodsmanagement.repository.ProductRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles transactional order placement and inventory stock deduction.
 */
@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderDetailsRepository orderDetailsRepository;

    public OrderService(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            OrderDetailsRepository orderDetailsRepository) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderDetailsRepository = orderDetailsRepository;
    }

    @Transactional
    public OrderDetails placeOrder(Long customerId, List<CartItemRequest> items) {
        if (customerId == null) {
            throw new IllegalArgumentException("Please select a customer.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Please add at least one product to the cart.");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Selected customer was not found."));

        OrderDetails order = new OrderDetails();
        order.setOrderId("Bill-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        order.setCustomer(customer);
        order.setOrderDate(LocalDate.now().format(ORDER_DATE_FORMAT));

        int totalPaid = 0;
        for (CartItemRequest req : items) {
            if (req.productId() == null || req.quantity() == null || req.quantity() <= 0) {
                throw new IllegalArgumentException("Every cart item must have a valid product and positive quantity.");
            }
            Product product = productRepository.findById(req.productId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + req.productId()));

            if (product.getQuantity() < req.quantity()) {
                throw new IllegalArgumentException(
                        "Product '" + product.getName() + "' is out of stock. Only " + product.getQuantity() + " left.");
            }

            product.setQuantity(product.getQuantity() - req.quantity());
            productRepository.save(product);

            int subTotal = product.getPrice() * req.quantity();
            totalPaid += subTotal;

            OrderItem line = new OrderItem();
            line.setProductId(product.getId());
            line.setProductName(product.getName());
            line.setProductDescription(product.getDescription());
            line.setUnitPrice(product.getPrice());
            line.setQuantity(req.quantity());
            line.setSubTotal(subTotal);
            order.addItem(line);
        }

        order.setTotalPaid(totalPaid);
        return orderDetailsRepository.save(order);
    }
}
