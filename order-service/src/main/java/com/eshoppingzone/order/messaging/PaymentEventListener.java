package com.eshoppingzone.order.messaging;

import com.eshoppingzone.order.dto.OrderEvent;
import com.eshoppingzone.order.entity.OrderStatus;
import com.eshoppingzone.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final OrderService orderService;

    @RabbitListener(queues = "${rabbitmq.queue.payment-completed}")
    public void handlePaymentCompleted(OrderEvent event) {
        log.info("Received payment completed event for order: {}", event.getOrderNumber());

        try {
            if ("PAYMENT_SUCCEEDED".equals(event.getEventType())) {
                orderService.updateOrderStatus(event.getOrderId(), OrderStatus.PAID);
                log.info("Order {} marked as PAID", event.getOrderNumber());
            } else if ("PAYMENT_FAILED".equals(event.getEventType())) {
                orderService.updateOrderStatus(event.getOrderId(), OrderStatus.PAYMENT_FAILED);
                log.info("Order {} marked as PAYMENT_FAILED", event.getOrderNumber());
            }
        } catch (Exception e) {
            log.error("Error processing payment event: {}", e.getMessage(), e);
        }
    }
}

