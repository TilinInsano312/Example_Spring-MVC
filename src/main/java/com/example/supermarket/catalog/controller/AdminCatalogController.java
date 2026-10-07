package com.example.supermarket.catalog.controller;

import com.example.supermarket.catalog.dto.CategoryRequest;
import com.example.supermarket.catalog.dto.CategoryResponse;
import com.example.supermarket.catalog.dto.ProductRequest;
import com.example.supermarket.catalog.dto.ProductResponse;
import com.example.supermarket.catalog.dto.StockRequest;
import com.example.supermarket.catalog.service.CatalogService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminCatalogController {
    private final CatalogService service;
    public AdminCatalogController(CatalogService service) { this.service = service; }

    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
        return service.createCategory(request);
    }
    @PutMapping("/categories/{id}")
    public CategoryResponse updateCategory(@PathVariable Integer id, @Valid @RequestBody CategoryRequest request) {
        return service.updateCategory(id, request);
    }
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Integer id) { service.deleteCategory(id); }

    @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        return service.createProduct(request);
    }
    @PutMapping("/products/{id}")
    public ProductResponse updateProduct(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        return service.updateProduct(id, request);
    }
    @PutMapping("/products/{id}/stock")
    public ProductResponse updateStock(@PathVariable Integer id, @Valid @RequestBody StockRequest request) {
        return service.updateStock(id, request);
    }
    @DeleteMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateProduct(@PathVariable Integer id) { service.deactivateProduct(id); }
}
