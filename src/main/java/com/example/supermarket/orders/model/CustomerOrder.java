package com.example.supermarket.orders.model;

import com.example.supermarket.users.model.UserAccount;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    private UserAccount user;
    @Column(nullable = false)
    private String status;
    @Column(nullable = false)
    private float total;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected CustomerOrder() {}
    public CustomerOrder(UserAccount user) {
        this.user = user; this.status = "PLACED";
        this.total = 0f; this.createdAt = Instant.now();
    }
    public Integer getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getStatus() { return status; }
    public float getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }
    public void addItem(OrderItem item) { items.add(item); total += item.getSubtotal(); }
}
