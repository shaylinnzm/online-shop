package org.example.model;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Order {
    private final String id;
    private final String userId;
    private final List<OrderItem> items;
    private final Address deliveryAddress;
    private final Money totalAmount;
    private final LocalDateTime createdAt;
    private OrderStatus status;

    public Order(String id, String userId, List<OrderItem> items, Address deliveryAddress, Money totalAmount) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Order items cannot be empty");
        this.items = List.copyOf(items);
        this.deliveryAddress = Objects.requireNonNull(deliveryAddress);
        this.totalAmount = Objects.requireNonNull(totalAmount);
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.PENDING_PAYMENT;
    }
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public List<OrderItem> getItems() { return items; }
    public Address getDeliveryAddress() { return deliveryAddress; }
    public Money getTotalAmount() { return totalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public OrderStatus getStatus() { return status; }
    public void markAsPaid() {
        if (this.status == OrderStatus.PAID) throw new IllegalStateException("Already paid");
        this.status = OrderStatus.PAID;
    }
    public void markAsFailed() {
        if (this.status == OrderStatus.PAID) throw new IllegalStateException("Cannot fail a paid order");
        this.status = OrderStatus.FAILED;
    }
}
