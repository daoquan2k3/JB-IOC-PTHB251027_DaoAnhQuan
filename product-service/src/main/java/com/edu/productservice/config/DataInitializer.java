package com.edu.productservice.config;

import com.edu.productservice.entity.Product;
import com.edu.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            Product p1 = new Product(null, "Bàn phím cơ DareU", 650000.0, 15);
            Product p2 = new Product(null, "Chuột Logitech G102", 400000.0, 0);

            productRepository.save(p1);
            productRepository.save(p2);
            System.out.println("Initialized sample products.");
        }
    }
}
