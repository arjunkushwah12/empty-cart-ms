package com.emptycart.cart_service.repository;

import com.emptycart.cart_service.domain.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem,Long> {

    List<CartItem> findByUserIdOrderByIdAsc(Long userId);
    Optional<CartItem> findByUserIdAndVendorProductId(Long userId, Long vendorProductId);
    @Transactional
    long deleteByUserId(Long userId);
    @Transactional
    long deleteByUserIdAndVendorProductId(Long userId, Long vendorProductId);
}
