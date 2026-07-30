package com.gbbikers.pitshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BookingRequest {
    @NotBlank
    private String customerName;
    @NotBlank
    private String phone;
    @NotBlank
    private String bikeModel;
    @NotBlank
    private String serviceType;
    @NotNull
    private LocalDate bookingDate;
    private String notes;
}
