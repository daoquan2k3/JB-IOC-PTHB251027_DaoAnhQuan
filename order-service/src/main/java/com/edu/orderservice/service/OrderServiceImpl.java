package com.edu.orderservice.service;

import com.edu.orderservice.service.ProductClient;
import com.edu.orderservice.dto.OrderRequest;
import com.edu.orderservice.dto.OrderResponse;
import com.edu.orderservice.dto.ProductDto;
import com.edu.orderservice.entity.Order;
import com.edu.orderservice.exception.BadRequestException;
import com.edu.orderservice.repository.OrderRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        ProductDto product;
        try {
            product = productClient.getProductById(request.getProductId());
        } catch (FeignException e) {
            if (e.status() == 404) {
                throw new BadRequestException("Sản phẩm không tồn tại");
            }
            throw new RuntimeException("Lỗi khi kết nối đến Product Service: " + e.getMessage());
        }

        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException("Sản phẩm không đủ số lượng tồn kho");
        }

        Order order = new Order();
        order.setProductId(product.getId());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(product.getPrice() * request.getQuantity());
        order.setCustomerName(request.getCustomerName());
        order.setStatus("CONFIRMED");

        Order savedOrder = orderRepository.save(order);
        return new OrderResponse(savedOrder.getId(), savedOrder.getTotalPrice(), savedOrder.getStatus());
    }
}
