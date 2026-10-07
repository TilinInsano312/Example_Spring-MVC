package com.example.supermarket.catalog.controller;

import com.example.supermarket.catalog.dto.CategoryResponse;
import com.example.supermarket.catalog.dto.ProductPage;
import com.example.supermarket.catalog.dto.ProductResponse;
import com.example.supermarket.catalog.service.CatalogService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogService service;
    public CatalogController(CatalogService service) { this.service = service; }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() { return service.categories(); }

    @GetMapping("/categories/{id}")
    public CategoryResponse category(@PathVariable Integer id) { return service.category(id); }

    @GetMapping("/products")
    public ProductPage products(@RequestParam(required = false) Integer categoryId,
                                                      @RequestParam(defaultValue = "0") @Min(0) int page,
                                                      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.products(categoryId, page, size);
    }

    @GetMapping("/products/{id}")
    public ProductResponse product(@PathVariable Integer id) { return service.product(id); }
}
