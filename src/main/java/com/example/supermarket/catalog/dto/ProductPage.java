package com.example.supermarket.catalog.dto;

import java.util.List;

public record ProductPage(List<ProductResponse> content, int number, int size,
                          long totalElements, int totalPages) {}
