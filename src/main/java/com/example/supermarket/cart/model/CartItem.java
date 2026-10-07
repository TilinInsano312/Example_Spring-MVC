package com.example.supermarket.cart.model;

import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.users.model.UserAccount;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    private UserAccount user;
    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @Column(nullable = false)
    private int quantity;

    protected CartItem() {}
    public CartItem(UserAccount user, Product product, int quantity) {
        this.user = user; this.product = product; this.quantity = quantity;
    }
    public Integer getId() { return id; }
    public UserAccount getUser() { return user; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
