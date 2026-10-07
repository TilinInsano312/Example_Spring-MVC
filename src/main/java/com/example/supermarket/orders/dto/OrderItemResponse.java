package com.example.supermarket.orders.dto;

public record OrderItemResponse(Integer productId, String productName, int quantity,
                                float unitPrice, float subtotal) {}
