package com.goodsmanagement.repository;

import com.goodsmanagement.model.OrderDetails;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for {@link OrderDetails} persistence.
 */
public interface OrderDetailsRepository extends JpaRepository<OrderDetails, Long> {

    @EntityGraph(attributePaths = {"customer"})
    List<OrderDetails> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"customer"})
    List<OrderDetails> findByCustomerIdOrderByIdDesc(Long customerId);

    @EntityGraph(attributePaths = {"customer", "items"})
    Optional<OrderDetails> findByOrderId(String orderId);
}
