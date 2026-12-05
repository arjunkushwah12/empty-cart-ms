package com.emptycart.product_service.repository;

import com.emptycart.product_service.domain.VendorProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface VendorProductRepository extends JpaRepository<VendorProduct, Long> {

//    List<VendorProduct> findByParentIdInAndActiveTrue(Collection<Long> parentIds);
//    List<VendorProduct> findByProductIdAndActiveTrue(Long productId);
//    Page<VendorProduct> findByVendorUserId(Long VendorUserId, Pageable pageable);
//    boolean existsByProductIdAndVendorUserId(Long productId, Long vendorUserId);
//    Optional<VendorProduct>  findByIdAndVendorUserId(Long id, Long vendorUserId);
List<VendorProduct> findByProductIdInAndActiveTrue(Collection<Long> productIds);
    List<VendorProduct> findByProductIdAndActiveTrue(Long productId);
    Page<VendorProduct> findByVendorUserId(Long vendorUserId, Pageable pageable);
    boolean existsByProductIdAndVendorUserId(Long productId, Long vendorUserId);
    Optional<VendorProduct> findByIdAndVendorUserId(Long id, Long vendorUserId);
}
