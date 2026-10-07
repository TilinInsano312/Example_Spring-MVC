package com.example.supermarket.catalog.dto;

public record ProductResponse(Integer id, Integer categoryId, String name, String description,
                              float price, int stock, boolean active) {}
