package org.example;

import org.example.cli.StoreConsoleApp;
import org.example.model.Money;
import org.example.service.OrderService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.UserService;

/**
 * Main application bootstrap initializing services, seeding catalog items, and launching CLI.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Initialize core services using Dependency Injection
        UserService userService = new UserService();
        ProductService productService = new ProductService();
        OrderService orderService = new OrderService(userService, productService);
        ReviewService reviewService = new ReviewService(orderService);

        // 2. Preload predictable sample merchandise for convenient testing
        productService.createProductWithId(
                "PROD-101",
                "ThinkPad X1 Carbon",
                "Flagship ultrabook with Core i7 and 16GB RAM",
                Money.of(45000000.0),
                10,
                "CAT-1"
        );
        productService.createProductWithId(
                "PROD-102",
                "Clean Code Book",
                "A Handbook of Agile Software Craftsmanship by Robert C. Martin",
                Money.of(350000.0),
                25,
                "CAT-2"
        );
        productService.createProductWithId(
                "PROD-103",
                "Wireless Optical Mouse",
                "Ergonomic rechargeable 2.4GHz wireless mouse",
                Money.of(450000.0),
                15,
                "CAT-1"
        );

        // 3. Launch the interactive console application
        StoreConsoleApp app = new StoreConsoleApp(userService, productService, orderService, reviewService);
        app.start();
    }
}