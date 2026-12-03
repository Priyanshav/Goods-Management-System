package com.goodsmanagement.repository;

import com.goodsmanagement.model.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for {@link Customer} persistence.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findAllByOrderByIdAsc();
}
