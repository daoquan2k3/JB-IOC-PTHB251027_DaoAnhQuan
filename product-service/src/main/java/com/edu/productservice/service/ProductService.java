package com.edu.productservice.service;

import com.edu.productservice.dto.ProductResponse;
import com.edu.productservice.entity.Product;

public interface ProductService {
    ProductResponse getProductById(Long id);
    Product save(Product product);
}
