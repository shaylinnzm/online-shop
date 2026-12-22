package org.example.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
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
import org.example.repository.OrderRepository;

public class OrderService {

    private final Map<String, ShoppingCart> userCarts = new HashMap<>();
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductService productService;
    private final PaymentGateway paymentGateway;

    public OrderService(
            OrderRepository orderRepository,
            UserService userService,
            ProductService productService,
            PaymentGateway paymentGateway) {
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.userService = Objects.requireNonNull(userService);
        this.productService = Objects.requireNonNull(productService);
        this.paymentGateway = Objects.requireNonNull(paymentGateway);
    }

    public ShoppingCart getCart(String userId) {
        return userCarts.computeIfAbsent(userId, k -> new ShoppingCart());
    }

    public void addItemToCart(String userId, String productId, int count) {
        Product product = productService.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        if (!product.isAvailableForPurchase()) {
            throw new IllegalStateException("Product not available: " + product.getName());
        }
        ShoppingCart cart = getCart(userId);
        int alreadyInCart = cart.getItems().stream()
                .filter(i -> i.product().getId().equals(productId))
                .mapToInt(i -> i.quantity().value())
                .sum();
        if (alreadyInCart + count > product.getStock()) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds stock (" + product.getStock() + ", already in cart: " + alreadyInCart + ")");
        }
        cart.addItem(product, new Quantity(count));
    }

    public void updateCartItemQuantity(String userId, String productId, int newCount) {
        Product product = productService.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        if (!product.isAvailableForPurchase()) {
            throw new IllegalStateException("Product not available: " + product.getName());
        }
        if (newCount > product.getStock()) {
            throw new IllegalArgumentException("Exceeds stock: " + product.getStock());
        }
        getCart(userId).updateQuantity(productId, new Quantity(newCount));
    }

    public void removeCartItem(String userId, String productId) {
        getCart(userId).removeItem(productId);
    }

    public void clearCart(String userId) {
        getCart(userId).clear();
    }

    public Order checkout(String userId, String addressId) {
        User user = userService.findUserById(userId).orElseThrow();
        ShoppingCart cart = getCart(userId);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cannot checkout empty cart");
        }

        Address selectedAddress = user.getAddresses().stream()
                .filter(a -> a.id().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid address: " + addressId));

        for (CartItem item : cart.getItems()) {
            Product currentProduct = productService.findProductById(item.product().getId()).orElseThrow();
            if (currentProduct.getStock() < item.quantity().value()) {
                throw new IllegalStateException("Product out of stock: " + currentProduct.getName());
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

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        Order order = new Order(orderId, userId, orderItems, selectedAddress, cart.calculateTotal());
        orderRepository.save(order);
        cart.clear();
        return order;
    }

    public boolean processPayment(String orderId, Money paymentAmount) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("Order already paid");
        }

        if (order.getTotalAmount().compareTo(paymentAmount) != 0) {
            order.markAsFailed();
            orderRepository.save(order);
            return false;
        }

        for (OrderItem item : order.getItems()) {
            Product product = productService.findProductById(item.productId())
                    .orElseThrow(() -> new IllegalStateException("Product not found: " + item.productId()));
            if (product.getStock() < item.quantity().value()) {
                order.markAsFailed();
                orderRepository.save(order);
                throw new IllegalStateException(
                        "Insufficient inventory for " + product.getName() + " (stock: " + product.getStock() + ")");
            }
        }

        if (!paymentGateway.processPayment(orderId, paymentAmount)) {
            order.markAsFailed();
            orderRepository.save(order);
            return false;
        }

        for (OrderItem item : order.getItems()) {
            productService.adjustStock(item.productId(), -item.quantity().value());
        }

        order.markAsPaid();
        orderRepository.save(order);
        return true;
    }

    public List<Order> getUserOrders(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public Optional<Order> findOrderById(String orderId) {
        return orderRepository.findById(orderId);
    }

    public List<Order> getAllOrdersForAdmin(OrderStatus statusFilter) {
        List<Order> all = orderRepository.findAll();
        if (statusFilter == null) return all;
        return all.stream().filter(o -> o.getStatus() == statusFilter).toList();
    }
}