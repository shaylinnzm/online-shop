package org.example.cli;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import org.example.model.Address;
import org.example.model.CartItem;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.ShoppingCart;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.OrderService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.UserService;

/**
 * Command-Line Interface providing terminal interactive workflows for guests, customers, and admins.
 */
public class StoreConsoleApp {

    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final Scanner scanner;
    private User currentUser;

    public StoreConsoleApp(
            UserService userService,
            ProductService productService,
            OrderService orderService,
            ReviewService reviewService) {
        this.userService = userService;
        this.productService = productService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printHeaderAndMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleRegister();
                case "2" -> handleLogin();
                case "3" -> handleLogout();
                case "4" -> handleBrowseAndSearch();
                case "5" -> handleCartOperations();
                case "6" -> handleCheckoutAndPay();
                case "7" -> handleOrderHistory();
                case "8" -> handleProfileAndAddresses();
                case "9" -> handleProductReview();
                case "10" -> handleForgotPassword();
                case "11" -> handleAdminPanel();
                case "0" -> {
                    if (currentUser != null) {
                        handleLogout();
                    }
                    running = false;
                    System.out.println("Thank you for visiting. Goodbye!");
                }
                default -> System.out.println("Invalid selection. Please choose an option from the menu.");
            }
        }
    }

    private void printHeaderAndMenu() {
        System.out.println("\n=======================================================");
        if (currentUser == null) {
            System.out.println(" CURRENT STATUS: [ GUEST ] (Browsing mode)");
        } else {
            System.out.println(" CURRENT USER: " + currentUser.getFullName()
                    + " | Identifier: " + currentUser.getIdentifier()
                    + " | Role: [ " + currentUser.getRole() + " ]");
        }
        System.out.println("=======================================================");
        System.out.println(" 1. Register New Account (Customer)");
        System.out.println(" 2. Login");
        System.out.println(" 3. Logout");
        System.out.println(" 4. Browse Catalog, Categories & Search");
        System.out.println(" 5. Shopping Cart (View / Update / Remove / Clear)");
        System.out.println(" 6. Checkout & Pay Order");
        System.out.println(" 7. My Order History & Details");
        System.out.println(" 8. My Profile & Delivery Addresses");
        System.out.println(" 9. Submit Product Review & Rating");
        System.out.println(" 10. Forgot Password");
        System.out.println(" 11. Admin Management Panel");
        System.out.println(" 0. Exit");
        System.out.println("-------------------------------------------------------");
        System.out.print("Select an option: ");
    }

    private void handleRegister() {
        try {
            System.out.println("\n--- Customer Registration ---");
            System.out.print("Enter Email or Mobile: ");
            String id = scanner.nextLine().trim();
            System.out.print("Enter Full Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Password (min 6 chars): ");
            String pass = scanner.nextLine().trim();

            User registered = userService.registerCustomer(id, pass, name);
            currentUser = registered;
            System.out.println("Registration successful! You are now logged in as " + registered.getFullName());
        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private void handleLogin() {
        try {
            System.out.println("\n--- User Login ---");
            System.out.print("Enter Email or Mobile: ");
            String id = scanner.nextLine().trim();
            System.out.print("Enter Password: ");
            String pass = scanner.nextLine().trim();

            currentUser = userService.login(id, pass);
            System.out.println("Login successful! Welcome back, " + currentUser.getFullName()
                    + " [" + currentUser.getRole() + "]");
        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private void handleLogout() {
        if (currentUser != null) {
            userService.logout(currentUser.getId());
            System.out.println("Logged out successfully from " + currentUser.getFullName() + "'s account.");
            currentUser = null;
        } else {
            System.out.println("You are already in Guest mode. Nothing to log out.");
        }
    }

    private void handleBrowseAndSearch() {
        System.out.println("\n--- Product Catalog & Search ---");
        System.out.println("Active Categories:");
        for (Category c : productService.getActiveCategories()) {
            System.out.println(" - [" + c.getId() + "] " + c.getName());
        }

        System.out.print("\nSearch keyword (leave blank to show all): ");
        String query = scanner.nextLine().trim();

        System.out.print("Filter by Category ID (leave blank to ignore): ");
        String catId = scanner.nextLine().trim();

        System.out.print("Sort by (1. Cheapest, 2. Most Expensive, 3. Name): ");
        String sortChoice = scanner.nextLine().trim();
        String sortOption = switch (sortChoice) {
            case "1" -> "CHEAPEST";
            case "2" -> "EXPENSIVE";
            default -> "NAME";
        };

        List<Product> results = productService.searchAndFilter(query, catId, null, null, sortOption);
        if (results.isEmpty()) {
            System.out.println("No matching products found.");
            return;
        }

        System.out.println("\nFound " + results.size() + " product(s):");
        for (Product p : results) {
            System.out.printf(" [%s] %-22s | Price: %-16s | Stock: %-4d | Cat: %s%n",
                    p.getId(), p.getName(), p.getPrice(), p.getStock(), p.getCategoryId());
            System.out.println("     Description: " + p.getDescription());

            List<Review> revs = reviewService.getReviewsForProduct(p.getId());
            if (!revs.isEmpty()) {
                System.out.println("     Customer Reviews (" + revs.size() + "):");
                for (Review r : revs) {
                    System.out.println("       * Score: " + r.getRating().score() + "/5 - \"" + r.getComment() + "\"");
                }
            }
        }

        if (currentUser != null && currentUser.getRole() == UserRole.CUSTOMER) {
            System.out.print("\nDo you want to add an item to your cart? (y/n): ");
            if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                try {
                    System.out.print("Enter Product ID: ");
                    String pid = scanner.nextLine().trim();
                    System.out.print("Enter Quantity: ");
                    int qty = Integer.parseInt(scanner.nextLine().trim());
                    orderService.addItemToCart(currentUser.getId(), pid, qty);
                    System.out.println("Product successfully added to cart!");
                } catch (Exception e) {
                    System.out.println("Could not add product: " + e.getMessage());
                }
            }
        }
    }

    private void handleCartOperations() {
        if (currentUser == null) {
            System.out.println("Please login as a Customer to view and manage your shopping cart.");
            return;
        }
        if (currentUser.getRole() != UserRole.CUSTOMER) {
            System.out.println("Administrators do not maintain customer shopping carts.");
            return;
        }

        ShoppingCart cart = orderService.getCart(currentUser.getId());
        if (cart.isEmpty()) {
            System.out.println("\nYour shopping cart is currently empty.");
            return;
        }

        System.out.println("\n--- Your Shopping Cart ---");
        for (CartItem item : cart.getItems()) {
            System.out.printf("[%s] %-20s x %-3d = %s%n",
                    item.product().getId(),
                    item.product().getName(),
                    item.quantity().value(),
                    item.calculateSubtotal());
        }
        System.out.println("Total Amount: " + cart.calculateTotal());

        System.out.println("\nCart Options: 1. Update Quantity  2. Remove Item  3. Clear Entire Cart  0. Back");
        String op = scanner.nextLine().trim();
        try {
            switch (op) {
                case "1" -> {
                    System.out.print("Enter Product ID to update: ");
                    String pid = scanner.nextLine().trim();
                    System.out.print("Enter new quantity: ");
                    int q = Integer.parseInt(scanner.nextLine().trim());
                    orderService.updateCartItemQuantity(currentUser.getId(), pid, q);
                    System.out.println("Cart updated successfully.");
                }
                case "2" -> {
                    System.out.print("Enter Product ID to remove: ");
                    String pid = scanner.nextLine().trim();
                    orderService.removeCartItem(currentUser.getId(), pid);
                    System.out.println("Product removed from cart.");
                }
                case "3" -> {
                    orderService.clearCart(currentUser.getId());
                    System.out.println("Cart cleared completely.");
                }
            }
        } catch (Exception e) {
            System.out.println("Cart operation failed: " + e.getMessage());
        }
    }

    private void handleCheckoutAndPay() {
        if (currentUser == null || currentUser.getRole() != UserRole.CUSTOMER) {
            System.out.println("Please login as a Customer to place an order.");
            return;
        }
        ShoppingCart cart = orderService.getCart(currentUser.getId());
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty. Please add items before checking out.");
            return;
        }

        List<Address> addresses = currentUser.getAddresses();
        if (addresses.isEmpty()) {
            System.out.println("You have no saved delivery address! Please add one in Option 8 first.");
            return;
        }

        try {
            System.out.println("\nSelect a Delivery Address:");
            for (int i = 0; i < addresses.size(); i++) {
                Address a = addresses.get(i);
                System.out.printf("%d. [%s] %s, %s - %s%n", (i + 1), a.title(), a.province(), a.city(), a.detailedAddress());
            }
            System.out.print("Choice: ");
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            Address chosen = addresses.get(idx);

            System.out.println("Calculating final total...");
            Order order = orderService.checkout(currentUser.getId(), chosen.id());
            System.out.printf("Order successfully placed! ID: %s | Payable Amount: %s%n", order.getId(), order.getTotalAmount());

            System.out.print("Proceed with payment now? (y/n): ");
            if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                boolean paid = orderService.processPayment(order.getId(), order.getTotalAmount());
                if (paid) {
                    System.out.println("PAYMENT SUCCESSFUL! Order status changed to PAID.");
                } else {
                    System.out.println("Payment failed. Please retry from order history.");
                }
            }
        } catch (Exception e) {
            System.out.println("Checkout failed: " + e.getMessage());
        }
    }

    private void handleOrderHistory() {
        if (currentUser == null) {
            System.out.println("Please login to see order history.");
            return;
        }
        List<Order> orders = orderService.getUserOrders(currentUser.getId());
        if (orders.isEmpty()) {
            System.out.println("You have no past orders.");
            return;
        }

        System.out.println("\n--- Your Orders ---");
        for (Order o : orders) {
            System.out.printf("[%s] Date: %s | Status: %-15s | Total: %s%n",
                    o.getId(), o.getCreatedAt().toLocalDate(), o.getStatus(), o.getTotalAmount());
        }

        System.out.print("\nEnter Order ID to inspect details (or leave blank to return): ");
        String oid = scanner.nextLine().trim();
        if (!oid.isBlank()) {
            orderService.findOrderById(oid).ifPresentOrElse(order -> {
                if (currentUser.getRole() != UserRole.ADMIN
                        && !order.getUserId().equals(currentUser.getId())) {
                    System.out.println("Access denied: this order belongs to another customer.");
                    return;
                }
                System.out.println("\n--- Details for Order " + order.getId() + " ---");
                System.out.println("Status: " + order.getStatus());
                System.out.println("Recipient: " + order.getDeliveryAddress().recipientName()
                        + " (" + order.getDeliveryAddress().phoneNumber() + ")");
                System.out.println("Destination: " + order.getDeliveryAddress().detailedAddress());
                System.out.println("Items:");
                for (OrderItem line : order.getItems()) {
                    System.out.printf("  * %s (Qty: %d) = %s%n",
                            line.productName(), line.quantity().value(), line.calculateLineTotal());
                }
                System.out.println("Grand Total: " + order.getTotalAmount());

                if (currentUser.getRole() == UserRole.CUSTOMER
                        && (order.getStatus() == OrderStatus.PENDING_PAYMENT || order.getStatus() == OrderStatus.FAILED)) {
                    System.out.print("Pay this order now? (y/n): ");
                    if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                        try {
                            boolean paid = orderService.processPayment(order.getId(), order.getTotalAmount());
                            System.out.println(paid
                                    ? "PAYMENT SUCCESSFUL! Order status changed to PAID."
                                    : "Payment failed. Please try again later.");
                        } catch (Exception e) {
                            System.out.println("Payment error: " + e.getMessage());
                        }
                    }
                }
            }, () -> System.out.println("Order not found with ID: " + oid));
        }
    }

    private void handleProfileAndAddresses() {
        if (currentUser == null) {
            System.out.println("Please login first.");
            return;
        }
        System.out.println("\n--- User Profile ---");
        System.out.println("Name: " + currentUser.getFullName());
        System.out.println("Account: " + currentUser.getIdentifier());
        System.out.println("Role: " + currentUser.getRole());

        System.out.println("\n1. Edit Name  2. View Addresses  3. Add New Address  4. Remove Address  0. Back");
        String op = scanner.nextLine().trim();
        try {
            switch (op) {
                case "1" -> {
                    System.out.print("Enter updated full name: ");
                    String newName = scanner.nextLine().trim();
                    userService.updateProfile(currentUser.getId(), newName);
                    System.out.println("Profile updated!");
                }
                case "2" -> {
                    List<Address> addrs = currentUser.getAddresses();
                    if (addrs.isEmpty()) {
                        System.out.println("No addresses stored.");
                    } else {
                        addrs.forEach(a -> System.out.printf("[%s] %s | %s | %s%n",
                                a.id(), a.title(), a.recipientName(), a.detailedAddress()));
                    }
                }
                case "3" -> {
                    System.out.print("Address Title (e.g., Home, Work): ");
                    String title = scanner.nextLine().trim();
                    System.out.print("Recipient Name: ");
                    String rec = scanner.nextLine().trim();
                    System.out.print("Phone: ");
                    String phone = scanner.nextLine().trim();
                    System.out.print("Detailed Address: ");
                    String details = scanner.nextLine().trim();

                    Address a = new Address(UUID.randomUUID().toString().substring(0, 8),
                            rec, phone, "Tehran", "Tehran", details, "1234567890", title, true);
                    userService.addAddressToUser(currentUser.getId(), a);
                    System.out.println("Address successfully recorded.");
                }
                case "4" -> {
                    System.out.print("Enter Address ID to remove: ");
                    String aid = scanner.nextLine().trim();
                    boolean removed = userService.removeAddressFromUser(currentUser.getId(), aid);
                    System.out.println(removed ? "Address removed." : "No address found with ID: " + aid);
                }
            }
        } catch (Exception e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }

    private void handleProductReview() {
        if (currentUser == null || currentUser.getRole() != UserRole.CUSTOMER) {
            System.out.println("Please login as a Customer to submit a review.");
            return;
        }
        try {
            System.out.println("\n--- Write Product Review ---");
            System.out.print("Enter Product ID: ");
            String pid = scanner.nextLine().trim();
            System.out.print("Enter Rating Score (1 to 5): ");
            int score = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Comment Text: ");
            String comment = scanner.nextLine().trim();

            reviewService.submitReview(currentUser.getId(), pid, score, comment);
            System.out.println("Review published successfully!");
        } catch (Exception e) {
            System.out.println("Review rejected: " + e.getMessage());
        }
    }

    private void handleForgotPassword() {
        try {
            System.out.println("\n--- Password Reset ---");
            System.out.print("Enter your registered Email or Mobile: ");
            String id = scanner.nextLine().trim();
            System.out.print("Enter your new Password (min 6 characters): ");
            String newPass = scanner.nextLine().trim();

            userService.resetPassword(id, newPass);
            System.out.println("Password has been reset successfully! You can now login with your new password.");
        } catch (Exception e) {
            System.out.println("Password reset failed: " + e.getMessage());
        }
    }

    private void handleAdminPanel() {
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN) {
            System.out.println("Access Denied: Only users with the ADMIN role can access this console.");
            return;
        }

        System.out.println("\n==============================================");
        System.out.println("           ADMINISTRATOR CONTROL PANEL        ");
        System.out.println("==============================================");
        System.out.println("1. Create New Product");
        System.out.println("2. Adjust Product Inventory Stock");
        System.out.println("3. Deactivate Product");
        System.out.println("4. View All Orders in Store");
        System.out.println("0. Return to Main Menu");
        System.out.print("Select: ");

        String choice = scanner.nextLine().trim();
        try {
            switch (choice) {
                case "1" -> {
                    System.out.print("Product Name: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Description: ");
                    String desc = scanner.nextLine().trim();
                    System.out.print("Price (Tomans): ");
                    double price = Double.parseDouble(scanner.nextLine().trim());
                    System.out.print("Initial Stock: ");
                    int stock = Integer.parseInt(scanner.nextLine().trim());
                    StringBuilder categories = new StringBuilder("Available Categories: ");
                    for (Category c : productService.getActiveCategories()) {
                        categories.append("[").append(c.getId()).append("] ").append(c.getName()).append("  ");
                    }
                    System.out.println(categories.toString().trim());
                    System.out.print("Category ID: ");
                    String catId = scanner.nextLine().trim();

                    Product p = productService.createProduct(name, desc, Money.of(price), stock, catId);
                    System.out.println("Product successfully created with ID: " + p.getId());
                }
                case "2" -> {
                    System.out.print("Enter Product ID: ");
                    String pid = scanner.nextLine().trim();
                    System.out.print("Quantity Delta (positive to increase, negative to reduce): ");
                    int delta = Integer.parseInt(scanner.nextLine().trim());
                    productService.adjustStock(pid, delta);
                    System.out.println("Inventory successfully adjusted.");
                }
                case "3" -> {
                    System.out.print("Enter Product ID to deactivate: ");
                    String pid = scanner.nextLine().trim();
                    productService.deactivateProduct(pid);
                    System.out.println("Product deactivated from store shelves.");
                }
                case "4" -> {
                    System.out.print("Filter by status (PAID, PENDING_PAYMENT, FAILED, or empty for all): ");
                    String st = scanner.nextLine().trim();
                    OrderStatus filter = st.isBlank() ? null : OrderStatus.valueOf(st.toUpperCase());
                    List<Order> allOrders = orderService.getAllOrdersForAdmin(filter);
                    System.out.println("\nFound " + allOrders.size() + " order(s):");
                    for (Order o : allOrders) {
                        System.out.printf("[%s] Customer ID: %s | Status: %-15s | Total: %s%n",
                                o.getId(), o.getUserId(), o.getStatus(), o.getTotalAmount());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Admin operation error: " + e.getMessage());
        }
    }
}