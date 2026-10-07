package com.example.supermarket.orders.adapter;

import com.example.supermarket.cart.model.CartItem;
import com.example.supermarket.cart.repository.CartRepository;
import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.catalog.repository.ProductRepository;
import com.example.supermarket.orders.model.CustomerOrder;
import com.example.supermarket.orders.port.OrderPersistencePort;
import com.example.supermarket.orders.repository.OrderRepository;
import com.example.supermarket.users.model.UserAccount;
import com.example.supermarket.users.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class OrderJpaAdapter implements OrderPersistencePort {
    private final OrderRepository orders;
    private final CartRepository carts;
    private final ProductRepository products;
    private final UserRepository users;

    public OrderJpaAdapter(OrderRepository orders, CartRepository carts, ProductRepository products, UserRepository users) {
        this.orders = orders;
        this.carts = carts;
        this.products = products;
        this.users = users;
    }

    @Override
    public Optional<UserAccount> findUser(Integer userId) { return users.findById(userId); }

    @Override
    public List<CartItem> findCartItems(Integer userId) { return carts.findByUserId(userId); }

    @Override
    public Optional<Product> lockProduct(Integer productId) { return products.findByIdForUpdate(productId); }

    @Override
    public CustomerOrder saveOrder(CustomerOrder order) { return orders.saveAndFlush(order); }

    @Override
    public void deleteCartItems(List<CartItem> items) { carts.deleteAll(items); }

    @Override
    public List<CustomerOrder> findOrders(Integer userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public Optional<CustomerOrder> findOrder(Integer orderId, Integer userId) {
        return orders.findByIdAndUserId(orderId, userId);
    }
}
