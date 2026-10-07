package com.example.supermarket.orders.service;

import com.example.supermarket.orders.model.CustomerOrder;
import com.example.supermarket.orders.dto.OrderResponse;
import com.example.supermarket.orders.dto.PlaceOrderRequest;
import com.example.supermarket.orders.port.OrderPersistencePort;
import com.example.supermarket.orders.port.OrderResponsePort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.supermarket.cart.model.CartItem;
import com.example.supermarket.catalog.model.Category;
import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.shared.ApiException;
import com.example.supermarket.users.model.UserAccount;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class OrderServiceTest {
    private final OrderPersistencePort persistence = mock(OrderPersistencePort.class);
    private final OrderResponsePort responses = mock(OrderResponsePort.class);
    private final UserAccount user = mock(UserAccount.class);
    private final Integer userId = 1;
    private final Product product = new Product(new Category("Lácteos"), "Leche", null, 2.5f, 3);
    private OrderService service;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(product, "id", 1);
        service = new OrderService(persistence, responses);
        when(persistence.findUser(userId)).thenReturn(Optional.of(user));
        when(persistence.findCartItems(userId)).thenReturn(List.of(new CartItem(user, product, 2)));
        when(persistence.lockProduct(product.getId())).thenReturn(Optional.of(product));
    }

    @Test
    void createsOrderAndDecrementsStock() {
        when(persistence.saveOrder(any(CustomerOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service.place(new PlaceOrderRequest(userId));

        assertThat(product.getStock()).isEqualTo(1);
        verify(persistence).saveOrder(argThat(order -> Math.abs(order.getTotal() - 5f) < 0.0001f
            && order.getItems().size() == 1));
        verify(persistence).deleteCartItems(anyList());
    }

    @Test
    void rejectsInsufficientStockWithoutSaving() {
        product.setStock(1);
        assertThatThrownBy(() -> service.place(new PlaceOrderRequest(userId))).isInstanceOf(ApiException.class)
            .extracting("code").isEqualTo("INSUFFICIENT_STOCK");
        verify(persistence, never()).saveOrder(any(CustomerOrder.class));
        verify(persistence, never()).deleteCartItems(anyList());
        assertThat(product.getStock()).isEqualTo(1);
    }

    @Test
    void listsOrdersThroughPorts() {
        CustomerOrder order = new CustomerOrder(user);
        OrderResponse response = new OrderResponse(7, "PLACED", 5f, Instant.EPOCH, List.of());
        when(persistence.findOrders(userId)).thenReturn(List.of(order));
        when(responses.toResponse(order)).thenReturn(response);

        assertThat(service.list(userId)).containsExactly(response);
        verify(persistence).findOrders(userId);
    }

    @Test
    void onlyLoadsOrderOwnedByUser() {
        CustomerOrder order = new CustomerOrder(user);
        OrderResponse response = new OrderResponse(7, "PLACED", 5f, Instant.EPOCH, List.of());
        when(persistence.findOrder(7, userId)).thenReturn(Optional.of(order));
        when(responses.toResponse(order)).thenReturn(response);

        assertThat(service.get(userId, 7)).isSameAs(response);
        verify(persistence).findOrder(7, userId);
    }

    @Test
    void hidesOrdersNotOwnedByUser() {
        when(persistence.findOrder(7, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(userId, 7)).isInstanceOf(ApiException.class)
            .extracting("code").isEqualTo("ORDER_NOT_FOUND");
        verifyNoInteractions(responses);
    }
}
