package com.goodsmanagement.repository;

import com.goodsmanagement.model.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for {@link Product} persistence.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByIdAsc();

    boolean existsByCategoryId(Long categoryId);
}
