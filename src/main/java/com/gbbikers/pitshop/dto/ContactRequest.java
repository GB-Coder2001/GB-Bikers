package com.gbbikers.pitshop.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ContactRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String phone;
    private String email;
    @NotBlank
    private String subject;
    @NotBlank
    private String message;
}
