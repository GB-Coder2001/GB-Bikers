package com.gbbikers.pitshop.controller;

import com.gbbikers.pitshop.dto.BookingRequest;
import com.gbbikers.pitshop.entity.BookingStatus;
import com.gbbikers.pitshop.entity.ServiceBooking;
import com.gbbikers.pitshop.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<ServiceBooking> create(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.ok(bookingService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ServiceBooking> all() {
        return bookingService.findAll();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ServiceBooking updateStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        return bookingService.updateStatus(id, status);
    }
}
