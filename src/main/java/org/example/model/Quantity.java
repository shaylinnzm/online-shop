package org.example.model;
import java.util.Objects;

public record Quantity(int value) {
    public Quantity {
        if (value <= 0) {
            throw new IllegalArgumentException("Quantity must be strictly positive: " + value);
        }
    }
    public Quantity add(Quantity other) {
        Objects.requireNonNull(other, "Other quantity must not be null");
        return new Quantity(this.value + other.value);
    }
}
