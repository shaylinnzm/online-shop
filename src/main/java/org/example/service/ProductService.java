package org.example.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;

/**
 * Service managing product catalog, category lifecycles, searching, filtering, and inventory adjustments.
 */
public class ProductService {

    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, Category> categories = new HashMap<>();

    public ProductService() {
        seedInitialCategories();
    }

    private void seedInitialCategories() {
        Category digital = new Category("CAT-1", "Electronics");
        Category books = new Category("CAT-2", "Books");
        categories.put(digital.getId(), digital);
        categories.put(books.getId(), books);
    }

    public Category createCategory(String name) {
        String id = "CAT-" + (categories.size() + 1);
        Category category = new Category(id, name);
        categories.put(id, category);
        return category;
    }

    public List<Category> getActiveCategories() {
        return categories.values().stream()
                .filter(Category::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Creates a product with a predefined identifier (useful for seeding and predictable tests).
     */
    public Product createProductWithId(
            String id, String name, String description, Money price, int initialStock, String categoryId) {
        if (!categories.containsKey(categoryId) || !categories.get(categoryId).isActive()) {
            throw new IllegalArgumentException("Product category does not exist or is inactive: " + categoryId);
        }
        Product product = new Product(id, name, description, price, initialStock, categoryId);
        products.put(id, product);
        return product;
    }

    /**
     * Creates a new product with an auto-generated identifier.
     */
    public Product createProduct(String name, String description, Money price, int initialStock, String categoryId) {
        String id = "PROD-" + UUID.randomUUID().toString().substring(0, 8);
        return createProductWithId(id, name, description, price, initialStock, categoryId);
    }

    /**
     * Updates an existing product's details (User Story 34).
     */
    public void updateProduct(String productId, String name, String description, Money price) {
        Product product = getProductOrThrow(productId);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
    }

    /**
     * Deactivates a product so it can no longer be bought, without deleting historical records (User Story 35).
     */
    public void deactivateProduct(String productId) {
        Product product = getProductOrThrow(productId);
        product.setActive(false);
    }

    /**
     * Adjusts the product inventory stock (User Story 29).
     *
     * @param productId product identifier
     * @param delta     positive value to increase, negative value to decrease
     */
    public void adjustStock(String productId, int delta) {
        Product product = getProductOrThrow(productId);
        if (delta < 0) {
            product.decreaseStock(-delta);
        } else if (delta > 0) {
            product.increaseStock(delta);
        }
    }

    public Optional<Product> findProductById(String productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> getAllActiveProducts() {
        return products.values().stream()
                .filter(Product::isActive)
                .collect(Collectors.toList());
    }

    public List<Product> getAllProductsForAdmin() {
        return new ArrayList<>(products.values());
    }

    /**
     * Searches and filters products with multi-attribute criteria and sorting (User Stories 10, 11, 12).
     */
    public List<Product> searchAndFilter(
            String query,
            String categoryId,
            Money minPrice,
            Money maxPrice,
            String sortOption) {

        if (query != null && query.length() > 100) {
            throw new IllegalArgumentException("Search query cannot exceed 100 characters");
        }

        return products.values().stream()
                .filter(Product::isActive)
                .filter(p -> query == null || query.isBlank()
                        || p.getName().toLowerCase().contains(query.toLowerCase())
                        || p.getDescription().toLowerCase().contains(query.toLowerCase()))
                .filter(p -> categoryId == null || categoryId.isBlank() || p.getCategoryId().equalsIgnoreCase(categoryId))
                .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .sorted(resolveComparator(sortOption))
                .collect(Collectors.toList());
    }

    private Comparator<Product> resolveComparator(String sortOption) {
        if (sortOption == null) {
            return Comparator.comparing(Product::getName);
        }
        return switch (sortOption.toUpperCase()) {
            case "CHEAPEST" -> Comparator.comparing(Product::getPrice);
            case "EXPENSIVE" -> Comparator.comparing(Product::getPrice).reversed();
            default -> Comparator.comparing(Product::getName);
        };
    }

    private Product getProductOrThrow(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }
        return product;
    }
}