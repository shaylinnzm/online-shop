package org.example.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.repository.ProductRepository;

public class ProductService {

    public enum ProductSort {
        NAME {
            @Override
            public Comparator<Product> comparator() {
                return Comparator.comparing(Product::getName);
            }
        },
        CHEAPEST {
            @Override
            public Comparator<Product> comparator() {
                return Comparator.comparing(Product::getPrice);
            }
        },
        EXPENSIVE {
            @Override
            public Comparator<Product> comparator() {
                return Comparator.comparing(Product::getPrice).reversed();
            }
        };

        public abstract Comparator<Product> comparator();
    }

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(productRepository);
        seedInitialCategories();
    }

    private void seedInitialCategories() {
        productRepository.saveCategory(new Category("CAT-1", "Electronics"));
        productRepository.saveCategory(new Category("CAT-2", "Books"));
    }

    public Category createCategory(String name) {
        String id = "CAT-" + (productRepository.findAllCategories().size() + 1);
        Category c = new Category(id, name);
        productRepository.saveCategory(c);
        return c;
    }

    public List<Category> getActiveCategories() {
        return productRepository.findAllCategories().stream()
                .filter(Category::isActive)
                .collect(Collectors.toList());
    }

    public Product createProductWithId(String id, String name, String desc, Money price, int stock, String catId) {
        Category category = productRepository.findCategoryById(catId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + catId));
        if (!category.isActive()) throw new IllegalArgumentException("Category inactive: " + catId);
        Product p = new Product(id, name, desc, price, stock, catId);
        productRepository.save(p);
        return p;
    }

    public Product createProduct(String name, String desc, Money price, int stock, String catId) {
        String id = "PROD-" + UUID.randomUUID().toString().substring(0, 8);
        return createProductWithId(id, name, desc, price, stock, catId);
    }

    public void updateProduct(String productId, String name, String desc, Money price) {
        Product p = findProductById(productId).orElseThrow();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        productRepository.save(p);
    }

    public void deactivateProduct(String productId) {
        Product p = findProductById(productId).orElseThrow();
        p.setActive(false);
        productRepository.save(p);
    }

    public void adjustStock(String productId, int delta) {
        Product p = findProductById(productId).orElseThrow();
        if (delta < 0) p.decreaseStock(-delta);
        else if (delta > 0) p.increaseStock(delta);
        productRepository.save(p);
    }

    public Optional<Product> findProductById(String productId) {
        return productRepository.findById(productId);
    }

    public List<Product> getAllActiveProducts() {
        return productRepository.findAll().stream().filter(Product::isActive).toList();
    }

    public List<Product> getAllProductsForAdmin() {
        return productRepository.findAll();
    }

    public List<Product> searchAndFilter(String query, String categoryId, Money min, Money max, String sort) {
        if (query != null && query.length() > 100) {
            throw new IllegalArgumentException("Query string too long");
        }
        ProductSort sortOption = parseSort(sort);
        return productRepository.findAll().stream()
                .filter(Product::isActive)
                .filter(p -> query == null || query.isBlank() || p.getName().toLowerCase().contains(query.toLowerCase()))
                .filter(p -> categoryId == null || categoryId.isBlank() || p.getCategoryId().equalsIgnoreCase(categoryId))
                .filter(p -> min == null || p.getPrice().compareTo(min) >= 0)
                .filter(p -> max == null || p.getPrice().compareTo(max) <= 0)
                .sorted(sortOption.comparator())
                .collect(Collectors.toList());
    }

    private ProductSort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return ProductSort.NAME;
        }
        for (ProductSort option : ProductSort.values()) {
            if (option.name().equalsIgnoreCase(sort.trim())) {
                return option;
            }
        }
        return ProductSort.NAME;
    }
}
