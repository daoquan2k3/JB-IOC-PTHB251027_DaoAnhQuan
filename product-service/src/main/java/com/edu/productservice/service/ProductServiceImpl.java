package com.edu.productservice.service;

import com.edu.productservice.dto.ProductResponse;
import com.edu.productservice.entity.Product;
import com.edu.productservice.exception.ResourceNotFoundException;
import com.edu.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại với ID: " + id));
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getStockQuantity());
    }

    @Override
    public Product save(Product product) {
        return productRepository.save(product);
    }
}
