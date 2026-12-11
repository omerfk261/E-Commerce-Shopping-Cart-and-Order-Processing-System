package com.ecommerce.cart;

import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.ProductCategory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages a customer's shopping cart items with inventory checks and aggregate calculations.
 */
public class ShoppingCart {

    private final List<CartItem> items = new ArrayList<>();

    /**
     * Adds a product to the cart or increments its quantity if already present.
     *
     * @param product  product to add
     * @param quantity positive number of units
     * @throws IllegalArgumentException if product is null or quantity <= 0
     * @throws IllegalStateException    if requested quantity exceeds available stock
     */
    public void addProduct(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        CartItem existingItem = findItemByProductId(product.getId());
        int targetQuantity = (existingItem != null) ? existingItem.getQuantity() + quantity : quantity;

        if (targetQuantity > product.getStockQuantity()) {
            throw new IllegalStateException("Insufficient stock for product: " + product.getName());
        }

        if (existingItem != null) {
            existingItem.setQuantity(targetQuantity);
        } else {
            items.add(new CartItem(product, quantity));
        }
    }

    /**
     * Removes a product from the cart by its product ID.
     *
     * @param productId identifier of the product to remove
     * @return {@code true} if an item was removed, {@code false} if not found
     * @throws IllegalArgumentException if productId is null or blank
     */
    public boolean removeProduct(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID must not be null or blank.");
        }
        return items.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    /**
     * Updates the quantity of an existing item in the cart.
     *
     * @param productId   identifier of the product to update
     * @param newQuantity new positive quantity
     * @throws IllegalArgumentException if productId is invalid, newQuantity <= 0, or product is not in cart
     * @throws IllegalStateException    if newQuantity exceeds available stock
     */
    public void updateQuantity(String productId, int newQuantity) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID must not be null or blank.");
        }
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("New quantity must be greater than zero.");
        }

        CartItem item = findItemByProductId(productId);
        if (item == null) {
            throw new IllegalArgumentException("Product not found in cart: " + productId);
        }
        if (newQuantity > item.getProduct().getStockQuantity()) {
            throw new IllegalStateException("Insufficient stock for product: " + item.getProduct().getName());
        }
        item.setQuantity(newQuantity);
    }

    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (CartItem item : items) {
            subtotal += item.getLineTotal();
        }
        return subtotal;
    }

    public boolean containsAgeRestrictedItem() {
        for (CartItem item : items) {
            if (item.getProduct().isAgeRestricted()) {
                return true;
            }
        }
        return false;
    }

    public boolean containsCategory(ProductCategory category) {
        for (CartItem item : items) {
            if (item.getProduct().getCategory() == category) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getTotalItemCount() {
        int total = 0;
        for (CartItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Returns an unmodifiable view of the items in the cart to prevent external mutation.
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    private CartItem findItemByProductId(String productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                return item;
            }
        }
        return null;
    }
}
