package com.example.supermarket.orders.model;

import com.example.supermarket.catalog.model.Product;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(optional = false) @JoinColumn(name = "order_id")
    private CustomerOrder order;
    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @Column(name = "product_name", nullable = false)
    private String productName;
    @Column(nullable = false)
    private int quantity;
    @Column(name = "unit_price", nullable = false)
    private float unitPrice;
    @Column(nullable = false)
    private float subtotal;

    protected OrderItem() {}
    public OrderItem(CustomerOrder order, Product product, int quantity) {
        this.order = order; this.product = product;
        // El pedido conserva nombre y precio aunque el catálogo cambie después.
        this.productName = product.getName(); this.unitPrice = product.getPrice();
        this.quantity = quantity; this.subtotal = unitPrice * quantity;
    }
    public Integer getId() { return id; }
    public Product getProduct() { return product; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public float getUnitPrice() { return unitPrice; }
    public float getSubtotal() { return subtotal; }
}
