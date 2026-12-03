package com.goodsmanagement.repository;

import com.goodsmanagement.model.OrderDetails;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for {@link OrderDetails} persistence.
 */
public interface OrderDetailsRepository extends JpaRepository<OrderDetails, Long> {

    List<OrderDetails> findAllByOrderByIdDesc();

    List<OrderDetails> findByCustomerIdOrderByIdDesc(Long customerId);

    Optional<OrderDetails> findByOrderId(String orderId);
}
