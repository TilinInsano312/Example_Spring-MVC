package com.example.supermarket.orders.service;

import com.example.supermarket.cart.model.CartItem;
import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.orders.dto.OrderResponse;
import com.example.supermarket.orders.dto.PlaceOrderRequest;
import com.example.supermarket.orders.model.CustomerOrder;
import com.example.supermarket.orders.model.OrderItem;
import com.example.supermarket.orders.port.OrderPersistencePort;
import com.example.supermarket.orders.port.OrderResponsePort;
import com.example.supermarket.shared.ApiException;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderPersistencePort persistence;
    private final OrderResponsePort responses;

    public OrderService(OrderPersistencePort persistence, OrderResponsePort responses) {
        this.persistence = persistence;
        this.responses = responses;
    }

    @Transactional
    public OrderResponse place(PlaceOrderRequest request) {
        var user = persistence.findUser(request.userId())
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Usuario no disponible"));
        List<CartItem> items = persistence.findCartItems(request.userId()).stream()
            .sorted(Comparator.comparing(item -> item.getProduct().getId())).toList();
        if (items.isEmpty()) throw new ApiException(HttpStatus.CONFLICT, "EMPTY_CART", "El carrito está vacío");
        CustomerOrder order = new CustomerOrder(user);
        for (CartItem item : items) {
            // El bloqueo impide que dos compras gasten simultáneamente el mismo stock.
            Product product = persistence.lockProduct(item.getProduct().getId()).orElseThrow();
            if (!product.isActive()) throw new ApiException(HttpStatus.CONFLICT, "PRODUCT_UNAVAILABLE", "Producto no disponible");
            if (product.getStock() < item.getQuantity())
                throw new ApiException(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "Stock insuficiente para " + product.getName());
            product.decrementStock(item.getQuantity());
            order.addItem(new OrderItem(order, product, item.getQuantity()));
        }
        CustomerOrder saved = persistence.saveOrder(order);
        persistence.deleteCartItems(items);
        return responses.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list(Integer userId) {
        return persistence.findOrders(userId).stream().map(responses::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Integer userId, Integer id) {
        return persistence.findOrder(id, userId).map(responses::toResponse)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Pedido no encontrado"));
    }
}
