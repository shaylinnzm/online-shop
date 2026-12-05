package org.example.model;
import java.util.Objects;

public class Product {
    private final String id;
    private final String categoryId;
    private String name;
    private String description;
    private Money price;
    private int stock;
    private boolean active;

    public Product(String id, String name, String description, Money price, int initialStock, String categoryId) {
        this.id = Objects.requireNonNull(id);
        this.categoryId = Objects.requireNonNull(categoryId);
        setName(name);
        this.description = description == null ? "" : description;
        this.price = Objects.requireNonNull(price);
        if (initialStock < 0) throw new IllegalArgumentException("Initial stock cannot be negative");
        this.stock = initialStock;
        this.active = true;
    }
    public String getId() { return id; }
    public String getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        this.name = name;
    }
    public String getDescription() { return description; }
    public void setDescription(String desc) { this.description = desc == null ? "" : desc; }
    public Money getPrice() { return price; }
    public void setPrice(Money price) { this.price = Objects.requireNonNull(price); }
    public int getStock() { return stock; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isAvailableForPurchase() { return active && stock > 0; }

    public void decreaseStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (this.stock < amount) throw new IllegalStateException("Insufficient inventory");
        this.stock -= amount;
    }
    public void increaseStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        this.stock += amount;
    }
}
