package com.eshoppingzone.cart.service.impl;

import com.eshoppingzone.cart.client.ProductClient;
import com.eshoppingzone.cart.dto.*;
import com.eshoppingzone.cart.entity.Cart;
import com.eshoppingzone.cart.entity.CartItem;
import com.eshoppingzone.cart.exception.ResourceNotFoundException;
import com.eshoppingzone.cart.repository.CartItemRepository;
import com.eshoppingzone.cart.repository.CartRepository;
import com.eshoppingzone.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(String customerEmail) {
        Cart cart = getOrCreateCart(customerEmail);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse addToCart(String customerEmail, AddToCartRequest request) {
        log.info("Adding product {} to cart for customer: {}", request.getProductId(), customerEmail);

        ProductDTO product = productClient.getProductById(request.getProductId());
        
        if (product == null || !product.getActive()) {
            throw new ResourceNotFoundException("Product not found or not available");
        }

        Cart cart = getOrCreateCart(customerEmail);

        CartItem existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), request.getProductId())
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
            existingItem.setPrice(product.getPrice());
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .productId(product.getId())
                    .productName(product.getName())
                    .price(product.getPrice())
                    .quantity(request.getQuantity())
                    .imageUrl(product.getImageUrl())
                    .build();
            cart.getItems().add(newItem);
        }

        cart.recalculateTotal();
        cart = cartRepository.save(cart);

        log.info("Product added to cart successfully");
        return mapToResponse(cart);
    }

    @Override
    public CartResponse updateQuantity(String customerEmail, Long productId, UpdateQuantityRequest request) {
        log.info("Updating quantity for product {} in cart for customer: {}", productId, customerEmail);

        Cart cart = cartRepository.findByCustomerEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));

        item.setQuantity(request.getQuantity());
        cart.recalculateTotal();
        cart = cartRepository.save(cart);

        log.info("Quantity updated successfully");
        return mapToResponse(cart);
    }

    @Override
    public CartResponse removeFromCart(String customerEmail, Long productId) {
        log.info("Removing product {} from cart for customer: {}", productId, customerEmail);

        Cart cart = cartRepository.findByCustomerEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        cart.recalculateTotal();
        cart = cartRepository.save(cart);

        log.info("Product removed from cart successfully");
        return mapToResponse(cart);
    }

    @Override
    public void clearCart(String customerEmail) {
        log.info("Clearing cart for customer: {}", customerEmail);

        Cart cart = cartRepository.findByCustomerEmail(customerEmail).orElse(null);
        
        if (cart != null) {
            cart.getItems().clear();
            cart.setTotalAmount(BigDecimal.ZERO);
            cartRepository.save(cart);
        }

        log.info("Cart cleared successfully");
    }

    private Cart getOrCreateCart(String customerEmail) {
        return cartRepository.findByCustomerEmail(customerEmail)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .customerEmail(customerEmail)
                            .totalAmount(BigDecimal.ZERO)
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    private CartResponse mapToResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .customerEmail(cart.getCustomerEmail())
                .items(cart.getItems().stream()
                        .map(this::mapItemToResponse)
                        .collect(Collectors.toList()))
                .totalAmount(cart.getTotalAmount())
                .totalItems(cart.getItems().stream()
                        .mapToInt(CartItem::getQuantity)
                        .sum())
                .build();
    }

    private CartItemResponse mapItemToResponse(CartItem item) {
        return CartItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .imageUrl(item.getImageUrl())
                .build();
    }
}

