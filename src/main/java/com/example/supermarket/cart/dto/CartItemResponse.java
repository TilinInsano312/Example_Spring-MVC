package com.example.supermarket.cart.dto;

public record CartItemResponse(Integer productId, String name, float unitPrice,
                               int quantity, float subtotal) {}
