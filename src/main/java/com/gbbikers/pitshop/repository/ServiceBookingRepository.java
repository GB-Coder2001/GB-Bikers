package com.gbbikers.pitshop.repository;

import com.gbbikers.pitshop.entity.ServiceBooking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceBookingRepository extends JpaRepository<ServiceBooking, Long> {
}
