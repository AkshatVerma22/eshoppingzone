package com.eshoppingzone.payment.service;

import com.eshoppingzone.payment.dto.CreatePaymentRequest;
import com.eshoppingzone.payment.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse createPayment(String customerEmail, CreatePaymentRequest request);

    PaymentResponse getPaymentByOrderId(Long orderId);

    PaymentResponse getPaymentByOrderNumber(String orderNumber);

    void handleStripeWebhook(String payload, String sigHeader);
}

