package com.ecommerce.service;

import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Coupon;
import com.ecommerce.model.MembershipTier;
import com.ecommerce.model.OrderSummary;
import com.ecommerce.model.User;

/**
 * Core order checkout service responsible for validation, discount calculation,
 * shipping fee determination, and inventory deduction.
 */
public class OrderProcessor {

    public static final int LEGAL_AGE = 18;
    public static final double THRESHOLD_AMOUNT = 1000.0;
    public static final double THRESHOLD_DISCOUNT_RATE = 0.10;
    public static final double PREMIUM_DISCOUNT_RATE = 0.05;
    public static final double VIP_DISCOUNT_RATE = 0.10;
    public static final double MAX_DISCOUNT_RATE = 0.40;
    public static final double FREE_SHIPPING_THRESHOLD = 500.0;
    public static final double STANDARD_SHIPPING_FEE = 50.0;
    public static final double EXPRESS_SHIPPING_FEE = 35.0;

    /**
     * Processes checkout for a shopping cart and customer, applying eligible discounts,
     * calculating shipping fees, and deducting stock upon success.
     *
     * @param cart              customer's shopping cart
     * @param user              purchasing customer
     * @param coupon            optional promotional coupon (may be {@code null})
     * @param isExpressShipping whether express shipping is requested
     * @return immutable {@link OrderSummary} with full pricing breakdown
     * @throws IllegalArgumentException if cart/user is null, cart is empty, or coupon eligibility fails
     * @throws SecurityException        if user is blacklisted
     * @throws IllegalStateException    if age restriction, stock availability, or coupon expiration fails
     */
    public OrderSummary checkout(ShoppingCart cart, User user, Coupon coupon, boolean isExpressShipping) {
        validateCheckoutPreconditions(cart, user);

        double subtotal = cart.calculateSubtotal();

        double thresholdDiscount = (subtotal >= THRESHOLD_AMOUNT)
                ? subtotal * THRESHOLD_DISCOUNT_RATE
                : 0.0;

        double tierDiscount = subtotal * getTierDiscountRate(user.getMembershipTier());

        double couponDiscount = 0.0;
        String appliedCouponCode = null;
        if (coupon != null) {
            validateCoupon(coupon, cart, subtotal);
            couponDiscount = subtotal * coupon.getDiscountRate();
            appliedCouponCode = coupon.getCode();
        }

        double totalDiscount = thresholdDiscount + tierDiscount + couponDiscount;
        double maxAllowedDiscount = subtotal * MAX_DISCOUNT_RATE;
        if (totalDiscount > maxAllowedDiscount) {
            double excess = totalDiscount - maxAllowedDiscount;
            couponDiscount -= excess;
            totalDiscount = maxAllowedDiscount;
        }

        double discountedSubtotal = subtotal - totalDiscount;
        double shippingFee = calculateShippingFee(discountedSubtotal, user.getMembershipTier(), isExpressShipping);
        double finalTotal = discountedSubtotal + shippingFee;

        deductInventory(cart);

        return new OrderSummary(
                subtotal,
                thresholdDiscount,
                tierDiscount,
                couponDiscount,
                shippingFee,
                finalTotal,
                appliedCouponCode
        );
    }

    private void validateCheckoutPreconditions(ShoppingCart cart, User user) {
        if (cart == null) {
            throw new IllegalArgumentException("Shopping cart must not be null.");
        }
        if (user == null) {
            throw new IllegalArgumentException("User must not be null.");
        }
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Cannot checkout an empty shopping cart.");
        }
        if (user.isBlacklisted()) {
            throw new SecurityException("Checkout denied: user account is blacklisted.");
        }
        if (cart.containsAgeRestrictedItem() && user.getAge() < LEGAL_AGE) {
            throw new IllegalStateException("User must be at least 18 years old to purchase age-restricted items.");
        }
        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() > item.getProduct().getStockQuantity()) {
                throw new IllegalStateException("Insufficient stock during checkout for product: "
                        + item.getProduct().getName());
            }
        }
    }

    private void validateCoupon(Coupon coupon, ShoppingCart cart, double subtotal) {
        if (coupon.isExpired()) {
            throw new IllegalStateException("Coupon has expired: " + coupon.getCode());
        }
        if (subtotal < coupon.getMinOrderAmount()) {
            throw new IllegalArgumentException("Order subtotal does not meet coupon minimum amount.");
        }
        if (coupon.getApplicableCategory() != null && !cart.containsCategory(coupon.getApplicableCategory())) {
            throw new IllegalArgumentException("Coupon is not applicable to any product category in the cart.");
        }
    }

    private double getTierDiscountRate(MembershipTier tier) {
        if (tier == MembershipTier.VIP) {
            return VIP_DISCOUNT_RATE;
        }
        if (tier == MembershipTier.PREMIUM) {
            return PREMIUM_DISCOUNT_RATE;
        }
        return 0.0;
    }

    private double calculateShippingFee(double discountedSubtotal,
                                        MembershipTier tier,
                                        boolean isExpressShipping) {
        double shippingFee = 0.0;
        if (discountedSubtotal < FREE_SHIPPING_THRESHOLD && tier != MembershipTier.VIP) {
            shippingFee += STANDARD_SHIPPING_FEE;
        }
        if (isExpressShipping) {
            shippingFee += EXPRESS_SHIPPING_FEE;
        }
        return shippingFee;
    }

    private void deductInventory(ShoppingCart cart) {
        for (CartItem item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }
    }
}
