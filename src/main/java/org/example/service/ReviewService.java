package org.example.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.model.OrderStatus;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.repository.OrderRepository;
import org.example.repository.ReviewRepository;

public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;

    public ReviewService(ReviewRepository reviewRepository, OrderRepository orderRepository) {
        this.reviewRepository = Objects.requireNonNull(reviewRepository, "ReviewRepository cannot be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "OrderRepository cannot be null");
    }

    public Review submitReview(String userId, String productId, int score, String comment) {
        boolean purchased = orderRepository.findByUserId(userId).stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .flatMap(o -> o.getItems().stream())
                .anyMatch(i -> i.productId().equals(productId));
        if (!purchased) {
            throw new IllegalStateException("Cannot review an unpurchased product");
        }
        Review review = new Review(
                "REV-" + UUID.randomUUID().toString().substring(0, 8),
                userId,
                productId,
                new Rating(score),
                comment);
        reviewRepository.save(review);
        return review;
    }

    public List<Review> getReviewsForProduct(String productId) {
        return reviewRepository.findByProductId(productId);
    }
}
