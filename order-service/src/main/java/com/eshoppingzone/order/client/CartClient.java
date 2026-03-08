package com.eshoppingzone.order.client;

import com.eshoppingzone.order.dto.CartDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "cart-service")
public interface CartClient {

    @GetMapping("/api/cart")
    CartDTO getCart(@RequestHeader("Authorization") String token);

    @DeleteMapping("/api/cart")
    void clearCart(@RequestHeader("Authorization") String token);
}

