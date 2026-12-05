package org.example.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.Category;
import org.example.model.Product;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, Category> categories = new HashMap<>();

    @Override
    public void save(Product product) {
        products.put(product.getId(), product);
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    @Override
    public void saveCategory(Category category) {
        categories.put(category.getId(), category);
    }

    @Override
    public Optional<Category> findCategoryById(String id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAllCategories() {
        return new ArrayList<>(categories.values());
    }
}