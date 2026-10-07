package com.example.supermarket.orders.port;

import com.example.supermarket.cart.model.CartItem;
import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.orders.model.CustomerOrder;
import com.example.supermarket.users.model.UserAccount;
import java.util.List;
import java.util.Optional;

public interface OrderPersistencePort {
    Optional<UserAccount> findUser(Integer userId);
    List<CartItem> findCartItems(Integer userId);
    Optional<Product> lockProduct(Integer productId);
    CustomerOrder saveOrder(CustomerOrder order);
    void deleteCartItems(List<CartItem> items);
    List<CustomerOrder> findOrders(Integer userId);
    Optional<CustomerOrder> findOrder(Integer orderId, Integer userId);
}
