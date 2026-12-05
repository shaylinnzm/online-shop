package org.example.model;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount) implements Comparable<Money> {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        Objects.requireNonNull(amount, "Monetary amount cannot be null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Money amount cannot be negative: " + amount);
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
    public static Money of(double value) {
        return new Money(BigDecimal.valueOf(value));
    }
    public Money add(Money other) {
        Objects.requireNonNull(other, "Other money cannot be null");
        return new Money(this.amount.add(other.amount));
    }
    public Money multiply(int factor) {
        if (factor < 0) throw new IllegalArgumentException("Factor cannot be negative");
        return new Money(this.amount.multiply(BigDecimal.valueOf(factor)));
    }
    @Override
    public int compareTo(Money other) {
        Objects.requireNonNull(other);
        return this.amount.compareTo(other.amount);
    }
    @Override
    public String toString() {
        return amount.toPlainString() + " Tomans";
    }
}
