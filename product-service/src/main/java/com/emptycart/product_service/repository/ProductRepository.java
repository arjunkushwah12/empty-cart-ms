package com.emptycart.product_service.repository;

import com.emptycart.product_service.domain.Product;
import com.emptycart.product_service.domain.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByGlobalSku(String globalSku);
    boolean existsByCategoryId(Long categoryId);
    Page<Product> findByStatus(ProductStatus status, Pageable pageable);
    Page<Product> findByCreatedByUserId(Long userId, Pageable pageable);
    List<Product> findByIdIn(Collection<Long> ids);
}
