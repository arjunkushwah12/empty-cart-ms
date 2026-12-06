package com.emptycart.product_service.service;

import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import com.emptycart.platform.commons.model.PageResponse;
import com.emptycart.product_service.domain.Product;
import com.emptycart.product_service.domain.ProductStatus;
import com.emptycart.product_service.domain.VendorProduct;
import com.emptycart.product_service.dto.ListingLookupResponse;
import com.emptycart.product_service.dto.ListingRequest;
import com.emptycart.product_service.dto.ListingResponse;
import com.emptycart.product_service.dto.ListingUpdateRequest;
import com.emptycart.product_service.repository.ProductRepository;
import com.emptycart.product_service.repository.VendorProductRepository;
import com.emptycart.product_service.util.Paging;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VendorProductService {
    private final VendorProductRepository listings;
    private final ProductRepository products;

    public  VendorProductService(VendorProductRepository listings, ProductRepository products) {
        this.listings = listings;
        this.products = products;
    }

    @Transactional
    public ListingResponse create(Long vendorUserId, ListingRequest req) {
        Product product = products.findById(req.productId())
                .orElseThrow(()-> new NotFoundException("product not found"+req.productId()));
        boolean activeProduct = product.getStatus() == ProductStatus.ACTIVE;
        boolean ownPending = product.getStatus() == ProductStatus.PENDING
                && product.getCreatedByUserId().equals(vendorUserId);

        if(!activeProduct && !ownPending){
            throw new NotFoundException("product not found"+req.productId());
        }
        if(listings.existsByProductIdAndVendorUserId(product.getId(), vendorUserId)){
            throw new ConflictException("you have already listing for these product "+req.productId());
        }
        VendorProduct listing  = new VendorProduct(product, vendorUserId, req.shopName(), req.price(), req.stock(), req.conditionType(), req.sellerNotes());

        return  ListingResponse.of(listings.save(listing));
    }

    @Transactional
    public ListingResponse update(Long id, Long  vendorUserId, ListingUpdateRequest req) {
        VendorProduct v = listings.findByIdAndVendorUserId(id, vendorUserId)
                .orElseThrow(() -> new NotFoundException("Listing not found: " + id));
        v.setPrice(req.price());
        v.setStock(req.stock());
        v.setConditionType(req.conditionType());
        v.setSellerNotes(req.sellerNotes());
        v.setActive(req.active());
        return ListingResponse.of(v);
    }

    @Transactional
    public PageResponse<ListingResponse> mine(Long vendorUserId, int page, int size) {
        Page<VendorProduct> result = listings.findByVendorUserId(vendorUserId, Paging.of(page, size));
        return Paging.response(result,result.getContent().stream().map(ListingResponse::of).toList());
    }

    @Transactional(readOnly = true)
    public List<ListingLookupResponse> lookup(List<Long> ids) {
        if (ids.size() > 50) {
            throw new BadRequestException("At most 50 ids per lookup");
        }
        return listings.findAllById(ids).stream().map(ListingLookupResponse::of).toList();
    }
}
