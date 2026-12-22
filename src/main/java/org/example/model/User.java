package org.example.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class User {
    private final String id;
    private final String identifier;
    private final UserRole role;
    private String fullName;
    private String passwordHash;
    private boolean active;
    private final List<Address> addresses;

    public User(String id, String identifier, String fullName, String passwordHash, UserRole role) {
        this.id = Objects.requireNonNull(id);
        this.identifier = Objects.requireNonNull(identifier);
        this.fullName = Objects.requireNonNull(fullName);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.role = Objects.requireNonNull(role);
        this.active = true;
        this.addresses = new ArrayList<>();
    }
    public String getId() { return id; }
    public String getIdentifier() { return identifier; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name cannot be blank");
        this.fullName = fullName;
    }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String hash) { this.passwordHash = hash; }
    public UserRole getRole() { return role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<Address> getAddresses() { return Collections.unmodifiableList(addresses); }
    public void addAddress(Address address) { addresses.add(Objects.requireNonNull(address)); }
    public boolean removeAddress(String addressId) { return addresses.removeIf(a -> a.id().equals(addressId)); }
}
