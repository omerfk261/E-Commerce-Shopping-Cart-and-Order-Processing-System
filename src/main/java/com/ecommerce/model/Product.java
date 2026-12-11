package com.ecommerce.model;

/**
 * Represents a purchasable product with inventory tracking and category metadata.
 */
public class Product {

    private final String id;
    private final String name;
    private final double price;
    private int stockQuantity;
    private final ProductCategory category;

    public Product(String id, String name, double price, int stockQuantity, ProductCategory category) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product ID must not be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be null or blank.");
        }
        if (price < 0.0) {
            throw new IllegalArgumentException("Product price cannot be negative.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Product category must not be null.");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public boolean isAgeRestricted() {
        return category == ProductCategory.AGE_RESTRICTED;
    }

    /**
     * Reduces available stock after a validated purchase.
     *
     * @param quantity number of units to deduct
     * @throws IllegalArgumentException if quantity is not positive
     * @throws IllegalStateException    if stock is insufficient
     */
    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reduction quantity must be greater than zero.");
        }
        if (quantity > stockQuantity) {
            throw new IllegalStateException("Insufficient stock for product: " + name);
        }
        this.stockQuantity -= quantity;
    }
}
