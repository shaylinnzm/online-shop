package org.example.model;
import java.time.LocalDateTime;
import java.util.Objects;

public class Review {
    private final String id;
    private final String userId;
    private final String productId;
    private final Rating rating;
    private final String comment;
    private final LocalDateTime createdAt;

    public Review(String id, String userId, String productId, Rating rating, String comment) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.productId = Objects.requireNonNull(productId);
        this.rating = Objects.requireNonNull(rating);
        if (comment == null || comment.isBlank()) throw new IllegalArgumentException("Comment cannot be empty");
        if (comment.length() > 500) throw new IllegalArgumentException("Comment exceeds max limit of 500");
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getProductId() { return productId; }
    public Rating getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
