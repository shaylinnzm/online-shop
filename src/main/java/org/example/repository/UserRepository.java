package org.example.repository;

import java.util.Optional;
import org.example.model.User;

public interface UserRepository {
    void save(User user);
    Optional<User> findById(String id);
    Optional<User> findByIdentifier(String identifier);
    boolean existsByIdentifier(String identifier);
}