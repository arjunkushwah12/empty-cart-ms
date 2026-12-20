package com.emptycart.product_service.service;

import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import com.emptycart.product_service.domain.ProductStatus;
import com.emptycart.product_service.domain.ReservationStatus;
import com.emptycart.product_service.domain.StockReservation;
import com.emptycart.product_service.domain.VendorProduct;
import com.emptycart.product_service.dto.StockDtos;
import com.emptycart.product_service.repository.StockReservationRepository;
import com.emptycart.product_service.repository.VendorProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class StockService {

    private final VendorProductRepository listings;
    private final StockReservationRepository reservations;

    public StockService(VendorProductRepository listings, StockReservationRepository reservations) {
        this.listings = listings;
        this.reservations = reservations;
    }

    @Transactional
    public void reserve(StockDtos.ReserveRequest req) {
        if (reservations.existsByOrderId(req.orderId())) {
            return;   // retry of the same order: already reserved
        }
        req.items().stream()
                .sorted(Comparator.comparing(StockDtos.Line::listingId))   // same order for everyone
                .forEach(line -> {
                    VendorProduct v = findListing(line.listingId());
                    if (!v.isActive() || v.getProduct().getStatus() != ProductStatus.ACTIVE) {
                        throw new ConflictException("Item not available: " + line.listingId());
                    }
                    v.reserve(line.quantity());   // throws Conflict when stock is too low
                    reservations.save(new StockReservation(req.orderId(), v.getId(), line.quantity()));
                });
    }

    @Transactional
    public void confirm(Long orderId) {
        List<StockReservation> found = reservations.findByOrderId(orderId);
        if (found.isEmpty()) {
            throw new NotFoundException("No reservation for order " + orderId);
        }
        for (StockReservation r : found) {
            if (r.getStatus() == ReservationStatus.RESERVED) {
                findListing(r.getVendorProductId()).confirm(r.getQuantity());
                r.setStatus(ReservationStatus.CONFIRMED);
            }
        }
    }

    @Transactional
    public void release(Long orderId) {
        for (StockReservation r : reservations.findByOrderId(orderId)) {
            if (r.getStatus() == ReservationStatus.RESERVED) {
                findListing(r.getVendorProductId()).release(r.getQuantity());
                r.setStatus(ReservationStatus.RELEASED);
            }
        }
    }

    private VendorProduct findListing(Long id) {
        return listings.findById(id).orElseThrow(() -> new NotFoundException("Listing not found: " + id));
    }
}