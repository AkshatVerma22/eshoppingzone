package com.eshoppingzone.order.service;

import com.eshoppingzone.order.dto.CreateOrderRequest;
import com.eshoppingzone.order.dto.OrderResponse;
import com.eshoppingzone.order.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(String customerEmail, CreateOrderRequest request, String token);

    OrderResponse getOrderById(Long id, String customerEmail);

    OrderResponse getOrderByNumber(String orderNumber);

    List<OrderResponse> getOrdersByCustomer(String customerEmail);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(Long id, OrderStatus status);

    void updatePaymentIntent(String orderNumber, String paymentIntentId);
}

