package com.gbbikers.pitshop.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    @NotEmpty
    private List<OrderItemRequest> items;
    private String shippingAddress;
    private String paymentMethod; // UPI, CARD, COD
    // dummy payment fields (not persisted in detail, just validated)
    private String upiId;
    private String cardNumber;
}
