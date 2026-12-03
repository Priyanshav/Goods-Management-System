package com.goodsmanagement.repository;

import com.goodsmanagement.model.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for {@link Customer} persistence.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findAllByOrderByIdAsc();

    Optional<Customer> findFirstByEmailIgnoreCase(String email);
}
