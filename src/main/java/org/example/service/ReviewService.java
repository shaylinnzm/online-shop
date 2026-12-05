package org.example.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Rating;
import org.example.model.Review;

public class ReviewService {
    private final Map<String, Review> reviews = new HashMap<>();
    private final OrderService orderService;

    public ReviewService(OrderService orderService) {
        this.orderService = orderService;
    }
    public Review submitReview(String userId, String productId, int score, String comment) {
        boolean purchased = orderService.getUserOrders(userId).stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .flatMap(o -> o.getItems().stream())
                .anyMatch(i -> i.productId().equals(productId));
        if (!purchased) {
            throw new IllegalStateException("Cannot review an unpurchased product");
        }
        Review r = new Review("REV-" + UUID.randomUUID().toString().substring(0, 8), userId, productId, new Rating(score), comment);
        reviews.put(r.getId(), r);
        return r;
    }
    public List<Review> getReviewsForProduct(String productId) {
        return reviews.values().stream().filter(r -> r.getProductId().equals(productId)).collect(Collectors.toList());
    }
}
