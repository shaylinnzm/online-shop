package org.example.model;
import java.util.Objects;

public record CartItem(Product product, Quantity quantity) {
    public CartItem {
        Objects.requireNonNull(product);
        Objects.requireNonNull(quantity);
    }
    public Money calculateSubtotal() {
        return product.getPrice().multiply(quantity.value());
    }
}
