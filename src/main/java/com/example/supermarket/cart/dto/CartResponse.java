package com.example.supermarket.cart.dto;

import java.util.List;

public record CartResponse(List<CartItemResponse> items, float estimatedTotal) {}
