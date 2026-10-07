package com.example.supermarket.catalog.mapper;

import com.example.supermarket.catalog.dto.CategoryResponse;
import com.example.supermarket.catalog.model.Category;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toResponse(Category category);
}
