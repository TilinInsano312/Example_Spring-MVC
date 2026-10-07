package com.example.supermarket.orders.controller;

import com.example.supermarket.orders.dto.OrderResponse;
import com.example.supermarket.orders.dto.PlaceOrderRequest;
import com.example.supermarket.orders.service.OrderService;
import com.example.supermarket.shared.CurrentUser;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService service;
    private final CurrentUser currentUser;

    public OrderController(OrderService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@AuthenticationPrincipal Jwt jwt) {
        return service.place(new PlaceOrderRequest(currentUser.requireId(jwt)));
    }

    @GetMapping
    public List<OrderResponse> list(@AuthenticationPrincipal Jwt jwt) { return service.list(currentUser.requireId(jwt)); }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id) {
        return service.get(currentUser.requireId(jwt), id);
    }
}
