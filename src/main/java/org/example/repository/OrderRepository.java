package org.example.repository;

import java.util.List;
import java.util.Optional;
import org.example.model.Order;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(String id);
    List<Order> findByUserId(String userId);
    List<Order> findAll();
}