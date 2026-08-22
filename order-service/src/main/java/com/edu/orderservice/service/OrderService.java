package com.edu.orderservice.service;

import com.edu.orderservice.dto.OrderRequest;
import com.edu.orderservice.dto.OrderResponse;
import com.edu.orderservice.entity.Order;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
}
