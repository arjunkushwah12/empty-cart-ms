package com.emptycart.product_service.service;

import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import com.emptycart.platform.commons.model.PageResponse;
import com.emptycart.product_service.domain.Category;
import com.emptycart.product_service.domain.Product;
import com.emptycart.product_service.domain.ProductStatus;
import com.emptycart.product_service.domain.VendorProduct;
import com.emptycart.product_service.dto.ListingResponse;
import com.emptycart.product_service.dto.ProductRequest;
import com.emptycart.product_service.dto.ProductResponse;
import com.emptycart.product_service.dto.ProductStatusRequest;
import com.emptycart.product_service.dto.ProductSummaryResponse;
import com.emptycart.product_service.repository.CategoryRepository;
import com.emptycart.product_service.repository.ProductRepository;
import com.emptycart.product_service.repository.ProductSearchRepository;
import com.emptycart.product_service.repository.VendorProductRepository;
import com.emptycart.product_service.util.Paging;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final VendorProductRepository listings;
    private final ProductSearchRepository search;

    public ProductService(ProductRepository products, CategoryRepository categories,
                          VendorProductRepository listings, ProductSearchRepository search) {
        this.products = products;
        this.categories = categories;
        this.listings = listings;
        this.search = search;
    }

    @Transactional
    public ProductResponse create(ProductRequest req, Long userId, boolean admin) {
        Category category = findCategory(req.categoryId());
        String sku = normalizeSku(req.globalSku());
        if (products.existsByGlobalSku(sku)) {
            throw new ConflictException("SKU already exists: " + sku);
        }
        ProductStatus status = admin ? ProductStatus.ACTIVE : ProductStatus.PENDING;
        Product p = new Product(req.name().trim(), req.description(), req.brand(),
                category, sku, userId, status);
        p.setImageUrl(req.imageUrl());
        return ProductResponse.of(products.save(p), List.of());
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product p = find(id);
        String sku = normalizeSku(req.globalSku());
        if (!sku.equals(p.getGlobalSku()) && products.existsByGlobalSku(sku)) {
            throw new ConflictException("SKU already exists: " + sku);
        }
        p.setName(req.name().trim());
        p.setDescription(req.description());
        p.setBrand(req.brand());
        p.setCategory(findCategory(req.categoryId()));
        p.setGlobalSku(sku);
        p.setImageUrl(req.imageUrl());
        return ProductResponse.of(p, List.of());
    }

    @Transactional
    public ProductResponse setStatus(Long id, ProductStatusRequest req) {
        Product p = find(id);
        if (req.status() == ProductStatus.PENDING) {
            throw new BadRequestException("Status must be ACTIVE or REJECTED");
        }
        if (req.status() == ProductStatus.REJECTED
                && (req.rejectionReason() == null || req.rejectionReason().isBlank())) {
            throw new BadRequestException("A rejection reason is required");
        }
        p.setStatus(req.status());
        p.setRejectionReason(req.status() == ProductStatus.REJECTED ? req.rejectionReason().trim() : null);
        return ProductResponse.of(p, List.of());
    }

    @Transactional(readOnly = true)
    public ProductResponse getPublic(Long id) {
        Product p = find(id);
        if (p.getStatus() != ProductStatus.ACTIVE) {
            throw new NotFoundException("Product not found: " + id);
        }
        List<ListingResponse> active = listings.findByProductIdAndActiveTrue(id).stream()
                .map(ListingResponse::of).toList();
        return ProductResponse.of(p, active);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> pending(int page, int size) {
        Page<Product> result = products.findByStatus(ProductStatus.PENDING, Paging.of(page, size));
        return Paging.response(result, result.getContent().stream()
                .map(p -> ProductResponse.of(p, List.of())).toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> mine(Long userId, int page, int size) {
        Page<Product> result = products.findByCreatedByUserId(userId, Paging.of(page, size));
        return Paging.response(result, result.getContent().stream()
                .map(p -> ProductResponse.of(p, List.of())).toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> search(String text, Long categoryId, int page, int size) {
        int pg = Paging.page(page);
        int sz = Paging.size(size);
        String path = categoryId == null ? null : findCategory(categoryId).getPath();

        ProductSearchRepository.Result found = search.search(text, categoryId, path, pg, sz);
        int totalPages = (int) Math.ceil((double) found.total() / sz);
        if (found.ids().isEmpty()) {
            return new PageResponse<>(List.of(), pg, sz, found.total(), totalPages);
        }

        Map<Long, Product> byId = products.findByIdIn(found.ids()).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, List<VendorProduct>> byProduct = listings.findByProductIdInAndActiveTrue(found.ids()).stream()
                .collect(Collectors.groupingBy(v -> v.getProduct().getId()));

        List<ProductSummaryResponse> items = found.ids().stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .map(p -> ProductSummaryResponse.of(p, byProduct.getOrDefault(p.getId(), List.of())))
                .toList();
        return new PageResponse<>(items, pg, sz, found.total(), totalPages);
    }

    private Product find(Long id) {
        return products.findById(id).orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }

    private static String normalizeSku(String sku) {
        return sku.trim().toUpperCase();
    }
}