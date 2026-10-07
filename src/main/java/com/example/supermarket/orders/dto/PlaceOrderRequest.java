package com.example.supermarket.orders.dto;

// Request interno: el endpoint de compra no recibe un ID de usuario del cliente.
public record PlaceOrderRequest(Integer userId) {}
