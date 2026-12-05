package org.example.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.example.model.Address;
import org.example.model.User;
import org.example.model.UserRole;

/**
 * Service managing user identities, authentication sessions, and customer profiles.
 */
public class UserService {

    private final Map<String, User> usersByIdentifier = new HashMap<>();
    private final Map<String, User> usersById = new HashMap<>();
    private final Set<String> activeSessionUserIds = new HashSet<>();

    public UserService() {
        // Bootstrap default Administrator account (US-28..36)
        registerInternal("admin@shop.com", "Admin@1234", "System Administrator", UserRole.ADMIN);
    }

    /**
     * Registers a new customer into the store.
     *
     * <p>REQUIRES: identifier and fullName non-blank, rawPassword length >= 6
     * <p>MODIFIES: usersByIdentifier, usersById
     * <p>EFFECTS: Creates and persists a new User entity with CUSTOMER role.
     */
    public User registerCustomer(String identifier, String rawPassword, String fullName) {
        validateRegistrationInput(identifier, rawPassword, fullName);
        return registerInternal(identifier, rawPassword, fullName, UserRole.CUSTOMER);
    }

    private User registerInternal(String identifier, String rawPassword, String fullName, UserRole role) {
        if (usersByIdentifier.containsKey(identifier)) {
            throw new IllegalArgumentException("User with this email/phone already exists: " + identifier);
        }
        String id = UUID.randomUUID().toString().substring(0, 8);
        String passwordHash = hashPassword(rawPassword);
        User user = new User(id, identifier, fullName, passwordHash, role);

        usersByIdentifier.put(identifier, user);
        usersById.put(id, user);
        return user;
    }

    /**
     * Authenticates credentials and starts a user session.
     */
    public User login(String identifier, String rawPassword) {
        if (identifier == null || identifier.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Identifier and password cannot be empty");
        }
        User user = usersByIdentifier.get(identifier);
        if (user == null || !user.isActive()) {
            throw new IllegalArgumentException("Invalid credentials or account is inactive");
        }
        String computedHash = hashPassword(rawPassword);
        if (!computedHash.equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        activeSessionUserIds.add(user.getId());
        return user;
    }

    public void logout(String userId) {
        activeSessionUserIds.remove(userId);
    }

    public boolean isUserLoggedIn(String userId) {
        return activeSessionUserIds.contains(userId);
    }

    public Optional<User> findUserById(String userId) {
        return Optional.ofNullable(usersById.get(userId));
    }

    /**
     * Updates customer profile full name (User Story 6).
     */
    public void updateProfile(String userId, String newFullName) {
        User user = getUserOrThrow(userId);
        user.setFullName(newFullName);
    }

    /**
     * Resets customer password when forgotten (User Story 4).
     */
    public void resetPassword(String identifier, String newPassword) {
        User user = usersByIdentifier.get(identifier);
        if (user == null) {
            throw new IllegalArgumentException("No account registered with identifier: " + identifier);
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters");
        }
        user.setPasswordHash(hashPassword(newPassword));
    }

    /**
     * Adds a delivery address to the user profile (User Story 7).
     */
    public void addAddressToUser(String userId, Address address) {
        User user = getUserOrThrow(userId);
        user.addAddress(address);
    }

    private User getUserOrThrow(String userId) {
        User user = usersById.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        return user;
    }

    private void validateRegistrationInput(String identifier, String rawPassword, String fullName) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Email or phone number is mandatory");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is mandatory");
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm missing in JVM runtime", e);
        }
    }
}