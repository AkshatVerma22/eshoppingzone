package com.eshoppingzone.product.service;

import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request, String merchantEmail);

    ProductResponse updateProduct(Long id, ProductRequest request, String merchantEmail);

    void deleteProduct(Long id, String merchantEmail);

    ProductResponse getProductById(Long id);

    List<ProductResponse> getAllProducts();

    List<ProductResponse> getProductsByMerchant(String merchantEmail);

    List<ProductResponse> getProductsByCategory(String category);

    List<ProductResponse> searchProducts(String name);

    void updateStock(Long id, Integer quantity);
}

