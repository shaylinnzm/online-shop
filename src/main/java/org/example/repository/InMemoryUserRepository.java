package org.example.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.User;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> byId = new HashMap<>();
    private final Map<String, User> byIdentifier = new HashMap<>();

    @Override
    public void save(User user) {
        byId.put(user.getId(), user);
        byIdentifier.put(user.getIdentifier(), user);
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public Optional<User> findByIdentifier(String identifier) {
        return Optional.ofNullable(byIdentifier.get(identifier));
    }

    @Override
    public boolean existsByIdentifier(String identifier) {
        return byIdentifier.containsKey(identifier);
    }
}