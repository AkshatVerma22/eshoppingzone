package com.eshoppingzone.payment.client;

import com.eshoppingzone.payment.dto.OrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "order-service")
public interface OrderClient {

    @GetMapping("/api/orders/number/{orderNumber}")
    OrderDTO getOrderByNumber(@PathVariable("orderNumber") String orderNumber);
}

