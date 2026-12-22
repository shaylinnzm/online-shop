package org.example.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.example.model.Review;

public class InMemoryReviewRepository implements ReviewRepository {
    private final Map<String, Review> reviews = new HashMap<>();

    @Override
    public void save(Review review) {
        reviews.put(review.getId(), Objects.requireNonNull(review));
    }

    @Override
    public List<Review> findByProductId(String productId) {
        List<Review> result = new ArrayList<>();
        for (Review review : reviews.values()) {
            if (review.getProductId().equals(productId)) {
                result.add(review);
            }
        }
        return result;
    }

    @Override
    public List<Review> findAll() {
        return new ArrayList<>(reviews.values());
    }
}
