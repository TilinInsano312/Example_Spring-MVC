package com.example.supermarket.cart.mapper;

import com.example.supermarket.cart.dto.CartItemResponse;
import com.example.supermarket.cart.model.CartItem;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "name", source = "product.name")
    @Mapping(target = "unitPrice", source = "product.price")
    @Mapping(target = "subtotal", expression = "java(item.getProduct().getPrice() * item.getQuantity())")
    CartItemResponse toResponse(CartItem item);
}
