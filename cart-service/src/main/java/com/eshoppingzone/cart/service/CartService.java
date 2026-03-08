package com.eshoppingzone.cart.service;

import com.eshoppingzone.cart.dto.AddToCartRequest;
import com.eshoppingzone.cart.dto.CartResponse;
import com.eshoppingzone.cart.dto.UpdateQuantityRequest;

public interface CartService {

    CartResponse getCart(String customerEmail);

    CartResponse addToCart(String customerEmail, AddToCartRequest request);

    CartResponse updateQuantity(String customerEmail, Long productId, UpdateQuantityRequest request);

    CartResponse removeFromCart(String customerEmail, Long productId);

    void clearCart(String customerEmail);
}

