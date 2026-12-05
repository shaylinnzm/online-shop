package org.example.model;
import java.util.Objects;

public record Address(
        String id,
        String recipientName,
        String phoneNumber,
        String province,
        String city,
        String detailedAddress,
        String postalCode,
        String title,
        boolean isDefault) {
    public Address {
        Objects.requireNonNull(id);
        Objects.requireNonNull(recipientName);
        Objects.requireNonNull(phoneNumber);
        Objects.requireNonNull(detailedAddress);
        if (recipientName.isBlank() || phoneNumber.isBlank() || detailedAddress.isBlank()) {
            throw new IllegalArgumentException("Critical address fields cannot be blank");
        }
    }
}
