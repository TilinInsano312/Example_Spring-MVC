package com.example.supermarket.orders.mapper;

import com.example.supermarket.orders.dto.OrderItemResponse;
import com.example.supermarket.orders.dto.OrderResponse;
import com.example.supermarket.orders.model.CustomerOrder;
import com.example.supermarket.orders.model.OrderItem;
import com.example.supermarket.orders.port.OrderResponsePort;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper extends OrderResponsePort {
    @Override
    OrderResponse toResponse(CustomerOrder order);
    @Mapping(target = "productId", source = "product.id")
    OrderItemResponse toResponse(OrderItem item);
}
