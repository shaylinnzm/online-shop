package org.example.model;
import java.util.Objects;

public record OrderItem(String productId, String productName, Money unitPrice, Quantity quantity) {
    public OrderItem {
        Objects.requireNonNull(productId);
        Objects.requireNonNull(productName);
        Objects.requireNonNull(unitPrice);
        Objects.requireNonNull(quantity);
    }
    public Money calculateLineTotal() {
        return unitPrice.multiply(quantity.value());
    }
}
