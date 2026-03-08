package com.eshoppingzone.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private Long id;
    private String customerEmail;
    private List<CartItemResponse> items;
    private BigDecimal totalAmount;
    private Integer totalItems;
}

