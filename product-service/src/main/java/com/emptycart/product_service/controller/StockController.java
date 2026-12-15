package com.emptycart.product_service.controller;

import com.emptycart.product_service.dto.StockDtos;
import com.emptycart.product_service.repository.StockReservationRepository;
import com.emptycart.product_service.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/stock")
public class StockController {
    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @PostMapping("/reserve")
    public ResponseEntity<Void> reserve(@Valid @RequestBody StockDtos.ReserveRequest req){
        service.reserve(req);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<Void> confirm(@PathVariable("orderId") Long orderId){
        service.confirm(orderId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{orderId}/release")
    public ResponseEntity<Void> release(@PathVariable("orderId") Long orderId){
        service.release(orderId);
        return ResponseEntity.noContent().build();
    }
}
