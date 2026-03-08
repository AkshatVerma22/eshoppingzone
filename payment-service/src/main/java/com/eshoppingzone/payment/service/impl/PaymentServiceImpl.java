package com.eshoppingzone.payment.service.impl;

import com.eshoppingzone.payment.client.OrderClient;
import com.eshoppingzone.payment.dto.*;
import com.eshoppingzone.payment.entity.Payment;
import com.eshoppingzone.payment.entity.PaymentStatus;
import com.eshoppingzone.payment.exception.PaymentException;
import com.eshoppingzone.payment.exception.ResourceNotFoundException;
import com.eshoppingzone.payment.messaging.PaymentEventPublisher;
import com.eshoppingzone.payment.repository.PaymentRepository;
import com.eshoppingzone.payment.service.PaymentService;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final PaymentEventPublisher eventPublisher;

    @Value("${stripe.api-key}")
    private String stripeApiKey;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    @Override
    public PaymentResponse createPayment(String customerEmail, CreatePaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderNumber());

        OrderDTO order = orderClient.getOrderByNumber(request.getOrderNumber());

        if (order == null) {
            throw new ResourceNotFoundException("Order not found");
        }

        // Check if payment already exists
        Payment existingPayment = paymentRepository.findByOrderNumber(request.getOrderNumber()).orElse(null);
        if (existingPayment != null && existingPayment.getStatus() == PaymentStatus.SUCCEEDED) {
            throw new PaymentException("Payment already completed for this order");
        }

        try {
            // Create Stripe PaymentIntent
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(order.getTotalAmount().multiply(new java.math.BigDecimal("100")).longValue())
                    .setCurrency("usd")
                    .setDescription("Payment for order " + order.getOrderNumber())
                    .putMetadata("order_number", order.getOrderNumber())
                    .putMetadata("customer_email", customerEmail)
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            Payment payment = Payment.builder()
                    .orderId(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .customerEmail(customerEmail)
                    .amount(order.getTotalAmount())
                    .currency("USD")
                    .stripePaymentIntentId(paymentIntent.getId())
                    .stripeClientSecret(paymentIntent.getClientSecret())
                    .status(PaymentStatus.PENDING)
                    .build();

            payment = paymentRepository.save(payment);

            log.info("Payment created successfully: {}", payment.getId());
            return mapToResponse(payment);

        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage(), e);
            throw new PaymentException("Failed to create payment: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        return mapToResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderNumber(String orderNumber) {
        Payment payment = paymentRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        return mapToResponse(payment);
    }

    @Override
    public void handleStripeWebhook(String payload, String sigHeader) {
        log.info("Processing Stripe webhook");

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            
            switch (event.getType()) {
                case "payment_intent.succeeded":
                    handlePaymentSucceeded(event);
                    break;
                case "payment_intent.payment_failed":
                    handlePaymentFailed(event);
                    break;
                default:
                    log.info("Unhandled event type: {}", event.getType());
            }
        } catch (SignatureVerificationException e) {
            log.error("Webhook signature verification failed: {}", e.getMessage());
            throw new PaymentException("Webhook signature verification failed");
        }
    }

    private void handlePaymentSucceeded(Event event) {
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject().orElse(null);

        if (paymentIntent == null) return;

        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntent.getId())
                .orElse(null);

        if (payment != null) {
            payment.setStatus(PaymentStatus.SUCCEEDED);
            paymentRepository.save(payment);

            // Publish payment success event
            eventPublisher.publishPaymentCompleted(PaymentEvent.builder()
                    .orderId(payment.getOrderId())
                    .orderNumber(payment.getOrderNumber())
                    .customerEmail(payment.getCustomerEmail())
                    .totalAmount(payment.getAmount())
                    .eventType("PAYMENT_SUCCEEDED")
                    .build());

            log.info("Payment succeeded for order: {}", payment.getOrderNumber());
        }
    }

    private void handlePaymentFailed(Event event) {
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject().orElse(null);

        if (paymentIntent == null) return;

        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntent.getId())
                .orElse(null);

        if (payment != null) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(paymentIntent.getLastPaymentError() != null 
                    ? paymentIntent.getLastPaymentError().getMessage() 
                    : "Payment failed");
            paymentRepository.save(payment);

            // Publish payment failed event
            eventPublisher.publishPaymentCompleted(PaymentEvent.builder()
                    .orderId(payment.getOrderId())
                    .orderNumber(payment.getOrderNumber())
                    .customerEmail(payment.getCustomerEmail())
                    .totalAmount(payment.getAmount())
                    .eventType("PAYMENT_FAILED")
                    .build());

            log.info("Payment failed for order: {}", payment.getOrderNumber());
        }
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .orderNumber(payment.getOrderNumber())
                .customerEmail(payment.getCustomerEmail())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .clientSecret(payment.getStripeClientSecret())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}

