package com.example.supermarket.orders.dto;

import java.time.Instant;
import java.util.List;

public record OrderResponse(Integer id, String status, float total, Instant createdAt,
                            List<OrderItemResponse> items) {}
