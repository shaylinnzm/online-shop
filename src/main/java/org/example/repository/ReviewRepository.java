package org.example.repository;

import java.util.List;
import org.example.model.Review;

public interface ReviewRepository {
    void save(Review review);
    List<Review> findByProductId(String productId);
    List<Review> findAll();
}
