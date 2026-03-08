package com.eshoppingzone.product.service.impl;

import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;
import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.exception.ResourceNotFoundException;
import com.eshoppingzone.product.exception.UnauthorizedException;
import com.eshoppingzone.product.repository.ProductRepository;
import com.eshoppingzone.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductResponse createProduct(ProductRequest request, String merchantEmail) {
        log.info("Creating new product: {} by merchant: {}", request.getName(), merchantEmail);

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .merchantEmail(merchantEmail)
                .active(true)
                .build();

        product = productRepository.save(product);
        log.info("Product created successfully with ID: {}", product.getId());

        return mapToResponse(product);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request, String merchantEmail) {
        log.info("Updating product ID: {} by merchant: {}", id, merchantEmail);

        Product product = findProductById(id);
        
        if (!product.getMerchantEmail().equals(merchantEmail)) {
            throw new UnauthorizedException("You are not authorized to update this product");
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());

        product = productRepository.save(product);
        log.info("Product updated successfully: {}", product.getId());

        return mapToResponse(product);
    }

    @Override
    public void deleteProduct(Long id, String merchantEmail) {
        log.info("Deleting product ID: {} by merchant: {}", id, merchantEmail);

        Product product = findProductById(id);
        
        if (!product.getMerchantEmail().equals(merchantEmail)) {
            throw new UnauthorizedException("You are not authorized to delete this product");
        }

        product.setActive(false);
        productRepository.save(product);
        log.info("Product soft deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return mapToResponse(findProductById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByMerchant(String merchantEmail) {
        return productRepository.findByMerchantEmail(merchantEmail).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void updateStock(Long id, Integer quantity) {
        log.info("Updating stock for product ID: {} to quantity: {}", id, quantity);
        
        Product product = findProductById(id);
        product.setQuantity(quantity);
        productRepository.save(product);
        
        log.info("Stock updated for product: {}", id);
    }

    private Product findProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .category(product.getCategory())
                .imageUrl(product.getImageUrl())
                .merchantEmail(product.getMerchantEmail())
                .active(product.getActive())
                .createdAt(product.getCreatedAt())
                .build();
    }
}

