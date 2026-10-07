package com.example.supermarket.orders.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;
import static org.mockito.Mockito.mock;

import com.example.supermarket.catalog.model.Category;
import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.users.model.UserAccount;
import org.junit.jupiter.api.Test;

class OrderItemTest {
    @Test
    void snapshotsPriceAndNameAtPurchase() {
        Product product = new Product(new Category("Lácteos"), "Leche", null, 2.5f, 8);
        CustomerOrder order = new CustomerOrder(mock(UserAccount.class));
        OrderItem item = new OrderItem(order, product, 3);
        product.update(product.getCategory(), "Leche nueva", null, 3.5f);

        assertThat(item.getProductName()).isEqualTo("Leche");
        assertThat(item.getUnitPrice()).isCloseTo(2.5f, offset(0.0001f));
        assertThat(item.getSubtotal()).isCloseTo(7.5f, offset(0.0001f));
    }
}
