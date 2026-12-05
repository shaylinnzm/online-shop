package org.example.model;
import java.util.Objects;

public class Category {
    private final String id;
    private String name;
    private boolean active;

    public Category(String id, String name) {
        this.id = Objects.requireNonNull(id);
        setName(name);
        this.active = true;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Category name cannot be empty");
        this.name = name;
    }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
