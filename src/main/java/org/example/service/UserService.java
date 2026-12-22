package org.example.service;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.example.model.Address;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.repository.UserRepository;

/**
 * Service managing user identities, authentication sessions, and customer profiles.
 * Fully refactored to comply with SRP and DIP principles.
 */
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Set<String> activeSessionUserIds = new HashSet<>();

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = Objects.requireNonNull(userRepository, "UserRepository cannot be null");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "PasswordEncoder cannot be null");
        // Bootstrap default Administrator account
        registerInternal("admin@shop.com", "Admin@1234", "System Administrator", UserRole.ADMIN);
    }

    /**
     * Registers a new customer into the store.
     *
     * <p>REQUIRES: identifier and fullName non-blank, rawPassword length >= 6
     * <p>MODIFIES: userRepository
     * <p>EFFECTS: Creates and persists a new User entity with CUSTOMER role.
     */
    public User registerCustomer(String identifier, String rawPassword, String fullName) {
        validateRegistrationInput(identifier, rawPassword, fullName);
        return registerInternal(identifier, rawPassword, fullName, UserRole.CUSTOMER);
    }

    private User registerInternal(String identifier, String rawPassword, String fullName, UserRole role) {
        if (userRepository.existsByIdentifier(identifier)) {
            throw new IllegalArgumentException("User with this email/phone already exists: " + identifier);
        }
        String id = UUID.randomUUID().toString().substring(0, 8);
        String encodedPass = passwordEncoder.encode(rawPassword);
        User user = new User(id, identifier, fullName, encodedPass, role);
        userRepository.save(user);
        return user;
    }

    /**
     * Authenticates credentials and starts a user session.
     */
    public User login(String identifier, String rawPassword) {
        if (identifier == null || identifier.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Identifier and password cannot be empty");
        }
        User user = userRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!user.isActive() || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials or account is inactive");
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
        return userRepository.findById(userId);
    }

    /**
     * Updates customer profile full name (User Story 6).
     */
    public void updateProfile(String userId, String newFullName) {
        if (newFullName == null || newFullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be blank");
        }
        User user = getUserOrThrow(userId);
        user.setFullName(newFullName);
        userRepository.save(user);
    }

    /**
     * Resets customer password when forgotten (User Story 4).
     */
    public void resetPassword(String identifier, String newPassword) {
        User user = userRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException("Identifier not found: " + identifier));
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Adds a delivery address to the user profile (User Story 7).
     */
    public void addAddressToUser(String userId, Address address) {
        User user = getUserOrThrow(userId);
        user.addAddress(address);
        userRepository.save(user);
    }

    public boolean removeAddressFromUser(String userId, String addressId) {
        User user = getUserOrThrow(userId);
        boolean removed = user.removeAddress(addressId);
        if (removed) {
            userRepository.save(user);
        }
        return removed;
    }

    private User getUserOrThrow(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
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
}