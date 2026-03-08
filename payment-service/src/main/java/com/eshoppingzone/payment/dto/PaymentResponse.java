package com.eshoppingzone.payment.dto;

import com.eshoppingzone.payment.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long id;
    private Long orderId;
    private String orderNumber;
    private String customerEmail;
    private BigDecimal amount;
    private String currency;
    private String clientSecret;
    private PaymentStatus status;
    private LocalDateTime createdAt;
}

