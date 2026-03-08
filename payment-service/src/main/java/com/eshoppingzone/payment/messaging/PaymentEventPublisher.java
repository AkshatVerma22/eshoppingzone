package com.eshoppingzone.payment.messaging;

import com.eshoppingzone.payment.dto.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.routing-key.payment-completed}")
    private String paymentCompletedRoutingKey;

    public void publishPaymentCompleted(PaymentEvent event) {
        log.info("Publishing payment event for order: {} with status: {}", 
                event.getOrderNumber(), event.getEventType());
        rabbitTemplate.convertAndSend(exchange, paymentCompletedRoutingKey, event);
        log.info("Payment event published successfully");
    }
}

