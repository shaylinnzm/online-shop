package org.example.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ShoppingCart {
    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public ShoppingCart() {
        checkRep();
    }
    private void checkRep() {
        assert items != null : "Items cannot be null";
        for (Map.Entry<String, CartItem> entry : items.entrySet()) {
            assert entry.getKey() != null;
            assert entry.getValue() != null;
            assert entry.getKey().equals(entry.getValue().product().getId());
            assert entry.getValue().quantity().value() > 0;
        }
    }
    public void addItem(Product product, Quantity quantity) {
        Objects.requireNonNull(product);
        Objects.requireNonNull(quantity);
        String productId = product.getId();
        if (items.containsKey(productId)) {
            CartItem existing = items.get(productId);
            items.put(productId, new CartItem(product, existing.quantity().add(quantity)));
        } else {
            items.put(productId, new CartItem(product, quantity));
        }
        checkRep();
    }
    public void updateQuantity(String productId, Quantity newQuantity) {
        if (!items.containsKey(productId)) throw new IllegalArgumentException("Product not in cart");
        Product p = items.get(productId).product();
        items.put(productId, new CartItem(p, newQuantity));
        checkRep();
    }
    public void removeItem(String productId) {
        items.remove(productId);
        checkRep();
    }
    public void clear() {
        items.clear();
        checkRep();
    }
    public boolean isEmpty() { return items.isEmpty(); }
    public Money calculateTotal() {
        Money total = Money.ZERO;
        for (CartItem item : items.values()) {
            total = total.add(item.calculateSubtotal());
        }
        return total;
    }
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }
}
