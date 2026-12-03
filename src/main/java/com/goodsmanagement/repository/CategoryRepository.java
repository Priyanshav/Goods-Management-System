package com.goodsmanagement.repository;

import com.goodsmanagement.model.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for {@link Category} persistence.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByIdAsc();

    boolean existsByNameIgnoreCase(String name);
}
