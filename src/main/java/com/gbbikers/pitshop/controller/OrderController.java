package com.gbbikers.pitshop.controller;

import com.gbbikers.pitshop.dto.OrderRequest;
import com.gbbikers.pitshop.entity.Order;
import com.gbbikers.pitshop.entity.OrderStatus;
import com.gbbikers.pitshop.security.UserPrincipal;
import com.gbbikers.pitshop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> place(@AuthenticationPrincipal UserPrincipal principal,
                                        @Valid @RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.placeOrder(principal.getId(), request));
    }

    @GetMapping("/my")
    public List<Order> myOrders(@AuthenticationPrincipal UserPrincipal principal) {
        return orderService.findByUser(principal.getId());
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Order> all() {
        return orderService.findAll();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Order updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return orderService.updateStatus(id, status);
    }
}
