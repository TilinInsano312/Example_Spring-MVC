package com.example.supermarket.catalog.mapper;

import com.example.supermarket.catalog.dto.ProductResponse;
import com.example.supermarket.catalog.model.Product;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "categoryId", source = "category.id")
    ProductResponse toResponse(Product product);
}
