package com.example.supermarket.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SetCartItemRequest(@NotNull Integer productId, @Min(1) int quantity) {}
