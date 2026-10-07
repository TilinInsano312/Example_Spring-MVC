package com.example.supermarket.catalog.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductRequest(@NotNull Integer categoryId,
                             @NotBlank @Size(max = 160) String name,
                             @Size(max = 1000) String description,
                             @NotNull @Positive Float price,
                             @NotNull @Min(0) Integer stock) {}
