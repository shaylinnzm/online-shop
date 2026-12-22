package org.example;

import org.example.cli.StoreConsoleApp;
import org.example.model.Money;
import org.example.repository.InMemoryOrderRepository;
import org.example.repository.InMemoryProductRepository;
import org.example.repository.InMemoryReviewRepository;
import org.example.repository.InMemoryUserRepository;
import org.example.repository.OrderRepository;
import org.example.repository.ProductRepository;
import org.example.repository.ReviewRepository;
import org.example.repository.UserRepository;
import org.example.service.MockPaymentGateway;
import org.example.service.OrderService;
import org.example.service.PasswordEncoder;
import org.example.service.PaymentGateway;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.Sha256PasswordEncoder;
import org.example.service.UserService;

public class Main {

    public static void main(String[] args) {
        UserRepository userRepo = new InMemoryUserRepository();
        ProductRepository productRepo = new InMemoryProductRepository();
        OrderRepository orderRepo = new InMemoryOrderRepository();
        ReviewRepository reviewRepo = new InMemoryReviewRepository();
        PasswordEncoder passwordEncoder = new Sha256PasswordEncoder();
        PaymentGateway paymentGateway = new MockPaymentGateway();

        UserService userService = new UserService(userRepo, passwordEncoder);
        ProductService productService = new ProductService(productRepo);
        OrderService orderService = new OrderService(orderRepo, userService, productService, paymentGateway);
        ReviewService reviewService = new ReviewService(reviewRepo, orderRepo);

        productService.createProductWithId("PROD-101", "ThinkPad X1 Carbon", "Ultrabook i7", Money.of(45000000.0), 10, "CAT-1");
        productService.createProductWithId("PROD-102", "Clean Code Book", "Agile Craftsmanship", Money.of(350000.0), 25, "CAT-2");
        productService.createProductWithId("PROD-103", "Wireless Optical Mouse", "2.4GHz Mouse", Money.of(450000.0), 15, "CAT-1");

        StoreConsoleApp app = new StoreConsoleApp(userService, productService, orderService, reviewService);
        app.start();
    }
}