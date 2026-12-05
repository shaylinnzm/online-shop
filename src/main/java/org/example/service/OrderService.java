package org.example.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.Address;
import org.example.model.CartItem;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.Quantity;
import org.example.model.ShoppingCart;
import org.example.model.User;

/**
 * Service managing shopping carts, checkout workflows, inventory commitment, and order records.
 */
public class OrderService {

    private final Map<String, ShoppingCart> userCarts = new HashMap<>();
    private final Map<String, Order> orders = new HashMap<>();
    private final UserService userService;
    private final ProductService productService;

    public OrderService(UserService userService, ProductService productService) {
        this.userService = Objects.requireNonNull(userService, "UserService cannot be null");
        this.productService = Objects.requireNonNull(productService, "ProductService cannot be null");
    }

    /**
     * Retrieves or creates a shopping cart for the specified user.
     *
     * @param userId the unique user identifier
     * @return the associated ShoppingCart instance
     */
    public ShoppingCart getCart(String userId) {
        return userCarts.computeIfAbsent(userId, k -> new ShoppingCart());
    }

    /**
     * Adds an item to the user's shopping cart after validating existence and inventory.
     */
    public void addItemToCart(String userId, String productId, int count) {
        Product product = productService.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        if (!product.isAvailableForPurchase()) {
            throw new IllegalStateException("Product is not available for purchase: " + product.getName());
        }
        if (count > product.getStock()) {
            throw new IllegalArgumentException(
                    "Requested quantity (" + count + ") exceeds available stock (" + product.getStock() + ")");
        }

        ShoppingCart cart = getCart(userId);
        cart.addItem(product, new Quantity(count));
    }

    /**
     * Updates the quantity of a specific product inside the cart.
     */
    public void updateCartItemQuantity(String userId, String productId, int newCount) {
        Product product = productService.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        if (newCount > product.getStock()) {
            throw new IllegalArgumentException(
                    "Requested quantity (" + newCount + ") exceeds available stock (" + product.getStock() + ")");
        }

        ShoppingCart cart = getCart(userId);
        cart.updateQuantity(productId, new Quantity(newCount));
    }

    /**
     * Removes an item completely from the user's shopping cart.
     */
    public void removeCartItem(String userId, String productId) {
        ShoppingCart cart = getCart(userId);
        cart.removeItem(productId);
    }

    /**
     * Empties the user's cart completely.
     */
    public void clearCart(String userId) {
        ShoppingCart cart = getCart(userId);
        cart.clear();
    }

    /**
     * Transforms the current cart into a formal pending Order.
     *
     * <p>REQUIRES: userId and addressId exist and belong to an authenticated user; cart is non-empty.
     * <p>MODIFIES: cart (empties it), orders map (stores new order).
     * <p>EFFECTS: Returns a newly constructed Order in PENDING_PAYMENT status.
     */
    public Order checkout(String userId, String addressId) {
        User user = userService.findUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        ShoppingCart cart = getCart(userId);

        if (cart.isEmpty()) {
            throw new IllegalStateException("Cannot initiate checkout with an empty shopping cart.");
        }

        Address selectedAddress = user.getAddresses().stream()
                .filter(a -> a.id().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Address does not belong to the user or does not exist: " + addressId));

        // Validate stock availability prior to order creation
        for (CartItem item : cart.getItems()) {
            Product currentProduct = productService.findProductById(item.product().getId()).orElseThrow();
            if (currentProduct.getStock() < item.quantity().value()) {
                throw new IllegalStateException(
                        "Product '" + currentProduct.getName() + "' is out of stock for checkout.");
            }
        }

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            orderItems.add(new OrderItem(
                    item.product().getId(),
                    item.product().getName(),
                    item.product().getPrice(),
                    item.quantity()
            ));
        }

        Money total = cart.calculateTotal();
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        Order order = new Order(orderId, userId, orderItems, selectedAddress, total);

        orders.put(orderId, order);
        cart.clear();
        return order;
    }

    /**
     * Completes payment verification, marks the order as paid, and deducts warehouse inventory.
     */
    public boolean processPayment(String orderId, Money paymentAmount) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("Order is already paid.");
        }

        if (order.getTotalAmount().compareTo(paymentAmount) != 0) {
            order.markAsFailed();
            return false;
        }

        // Atomically deduct inventory for each purchased item
        for (OrderItem item : order.getItems()) {
            productService.adjustStock(item.productId(), -item.quantity().value());
        }

        order.markAsPaid();
        return true;
    }

    public List<Order> getUserOrders(String userId) {
        return orders.values().stream()
                .filter(order -> order.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public Optional<Order> findOrderById(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    public List<Order> getAllOrdersForAdmin(OrderStatus statusFilter) {
        if (statusFilter == null) {
            return new ArrayList<>(orders.values());
        }
        return orders.values().stream()
                .filter(order -> order.getStatus() == statusFilter)
                .collect(Collectors.toList());
    }
}