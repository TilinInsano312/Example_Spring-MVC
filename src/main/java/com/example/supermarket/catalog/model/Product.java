package com.example.supermarket.catalog.model;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false)
    private float price;
    @Column(nullable = false)
    private int stock;
    @Column(nullable = false)
    private boolean active = true;
    @Version
    private Long version;

    protected Product() {}
    public Product(Category category, String name, String description, float price, int stock) {
        this.category = category; this.name = name;
        this.description = description; this.price = price; this.stock = stock;
    }
    public Integer getId() { return id; }
    public Category getCategory() { return category; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public float getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isActive() { return active; }
    public Long getVersion() { return version; }
    public void update(Category category, String name, String description, float price) {
        this.category = category; this.name = name; this.description = description; this.price = price;
    }
    public void setStock(int stock) { this.stock = stock; }
    public void deactivate() { this.active = false; }
    public void decrementStock(int quantity) { this.stock -= quantity; }
}
