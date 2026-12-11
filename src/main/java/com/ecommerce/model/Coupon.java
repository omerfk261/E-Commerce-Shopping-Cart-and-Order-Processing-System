package com.ecommerce.model;

/**
 * Represents a promotional discount coupon with eligibility constraints.
 */
public class Coupon {

    public static final double MIN_DISCOUNT_RATE = 0.0;
    public static final double MAX_DISCOUNT_RATE = 0.50;

    private final String code;
    private final double discountRate;
    private final double minOrderAmount;
    private final boolean expired;
    private final ProductCategory applicableCategory;

    public Coupon(String code,
                  double discountRate,
                  double minOrderAmount,
                  boolean expired,
                  ProductCategory applicableCategory) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Coupon code must not be null or blank.");
        }
        if (discountRate < MIN_DISCOUNT_RATE || discountRate > MAX_DISCOUNT_RATE) {
            throw new IllegalArgumentException("Coupon discount rate must be between 0.0 and 0.50.");
        }
        if (minOrderAmount < 0.0) {
            throw new IllegalArgumentException("Minimum order amount cannot be negative.");
        }
        this.code = code;
        this.discountRate = discountRate;
        this.minOrderAmount = minOrderAmount;
        this.expired = expired;
        this.applicableCategory = applicableCategory;
    }

    public String getCode() {
        return code;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public double getMinOrderAmount() {
        return minOrderAmount;
    }

    public boolean isExpired() {
        return expired;
    }

    /**
     * Returns the category this coupon applies to, or {@code null} if valid for all categories.
     */
    public ProductCategory getApplicableCategory() {
        return applicableCategory;
    }
}
