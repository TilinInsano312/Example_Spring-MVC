package com.example.supermarket.cart.service;

import com.example.supermarket.cart.dto.CartItemResponse;
import com.example.supermarket.cart.dto.CartResponse;
import com.example.supermarket.cart.dto.SetCartItemCommand;
import com.example.supermarket.cart.mapper.CartMapper;
import com.example.supermarket.cart.model.CartItem;
import com.example.supermarket.cart.repository.CartRepository;
import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.catalog.repository.ProductRepository;
import com.example.supermarket.shared.ApiException;
import com.example.supermarket.users.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
    private final CartRepository carts;
    private final ProductRepository products;
    private final UserRepository users;
    private final CartMapper mapper;

    public CartService(CartRepository carts, ProductRepository products, UserRepository users, CartMapper mapper) {
        this.carts = carts; this.products = products; this.users = users; this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public CartResponse get(Integer userId) {
        List<CartItemResponse> items = carts.findByUserId(userId).stream().map(mapper::toResponse).toList();
        float total = 0f;
        for (CartItemResponse item : items) total += item.subtotal();
        // El total del carrito es estimado; el pedido usa los precios vigentes al confirmar.
        return new CartResponse(items, total);
    }

    @Transactional
    public CartResponse setItem(SetCartItemCommand request) {
        var user = users.findById(request.userId())
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Usuario no disponible"));
        Product product = products.findByIdAndActiveTrue(request.productId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "Producto no encontrado"));
        CartItem item = carts.findByUserIdAndProductId(request.userId(), product.getId())
            .orElseGet(() -> new CartItem(user, product, request.quantity()));
        item.setQuantity(request.quantity());
        carts.save(item);
        return get(request.userId());
    }

    @Transactional
    public void removeItem(Integer userId, Integer productId) {
        CartItem item = carts.findByUserIdAndProductId(userId, productId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CART_ITEM_NOT_FOUND", "Producto no encontrado en el carrito"));
        carts.delete(item);
    }

    @Transactional
    public void clear(Integer userId) { carts.deleteByUserId(userId); }
}
