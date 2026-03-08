package com.eshoppingzone.order.messaging;

import com.eshoppingzone.order.dto.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.routing-key.order-created}")
    private String orderCreatedRoutingKey;

    public void publishOrderCreated(OrderEvent event) {
        log.info("Publishing order created event: {}", event.getOrderNumber());
        rabbitTemplate.convertAndSend(exchange, orderCreatedRoutingKey, event);
        log.info("Order created event published successfully");
    }
}

