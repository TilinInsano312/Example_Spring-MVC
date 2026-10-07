package com.example.supermarket.cart.controller;

import com.example.supermarket.cart.dto.CartResponse;
import com.example.supermarket.cart.dto.SetCartItemCommand;
import com.example.supermarket.cart.dto.SetCartItemRequest;
import com.example.supermarket.cart.service.CartService;
import com.example.supermarket.shared.CurrentUser;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService service;
    private final CurrentUser currentUser;

    public CartController(CartService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    public CartResponse get(@AuthenticationPrincipal Jwt jwt) { return service.get(currentUser.requireId(jwt)); }

    @PostMapping("/items")
    public CartResponse setItem(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SetCartItemRequest request) {
        return service.setItem(new SetCartItemCommand(currentUser.requireId(jwt), request.productId(), request.quantity()));
    }

    @DeleteMapping("/items/{productId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer productId) {
        service.removeItem(currentUser.requireId(jwt), productId);
    }

    @DeleteMapping @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(@AuthenticationPrincipal Jwt jwt) { service.clear(currentUser.requireId(jwt)); }
}
