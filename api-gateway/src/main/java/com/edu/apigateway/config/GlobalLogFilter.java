package com.edu.apigateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class GlobalLogFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(GlobalLogFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();
        LocalDateTime timestamp = LocalDateTime.now();

        // Format: [Timestamp] [HTTP_METHOD] [PATH] - Processing Request
        System.out.printf("[%s] [%s] [%s] - Processing Request%n", timestamp, method, path);
        logger.info("[{}] [{}] [{}] - Processing Request", timestamp, method, path);

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1; // Execute first
    }
}
