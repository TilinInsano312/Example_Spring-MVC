package com.example.supermarket.orders.port;

import com.example.supermarket.orders.dto.OrderResponse;
import com.example.supermarket.orders.model.CustomerOrder;

public interface OrderResponsePort {
    OrderResponse toResponse(CustomerOrder order);
}
