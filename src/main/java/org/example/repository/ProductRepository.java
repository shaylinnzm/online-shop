package org.example.repository;

import java.util.List;
import java.util.Optional;
import org.example.model.Category;
import org.example.model.Product;

public interface ProductRepository {
    void save(Product product);
    Optional<Product> findById(String id);
    List<Product> findAll();
    void saveCategory(Category category);
    Optional<Category> findCategoryById(String id);
    List<Category> findAllCategories();
}