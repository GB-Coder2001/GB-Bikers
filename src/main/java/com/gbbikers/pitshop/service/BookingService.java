package com.gbbikers.pitshop.service;

import com.gbbikers.pitshop.dto.BookingRequest;
import com.gbbikers.pitshop.entity.BookingStatus;
import com.gbbikers.pitshop.entity.ServiceBooking;
import com.gbbikers.pitshop.repository.ServiceBookingRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final ServiceBookingRepository bookingRepository;

    @Transactional
    public ServiceBooking create(BookingRequest req) {
        ServiceBooking booking = ServiceBooking.builder()
                .customerName(req.getCustomerName())
                .phone(req.getPhone())
                .bikeModel(req.getBikeModel())
                .serviceType(req.getServiceType())
                .bookingDate(req.getBookingDate())
                .notes(req.getNotes())
                .status(BookingStatus.PENDING)
                .build();
        return bookingRepository.save(booking);
    }

    public List<ServiceBooking> findAll() {
        return bookingRepository.findAll();
    }

    @Transactional
    public ServiceBooking updateStatus(Long id, BookingStatus status) {
        ServiceBooking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found: " + id));
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }
}
