package com.example.supermarket.cart.dto;

// Los datos del cliente llegan del token, nunca del cuerpo HTTP.
public record SetCartItemCommand(Integer userId, Integer productId, int quantity) {}
