package com.ecommerce.model;

/**
 * Immutable summary of a processed order containing pricing breakdown and applied coupon info.
 */
public class OrderSummary {

    private final double subtotal;
    private final double thresholdDiscount;
    private final double tierDiscount;
    private final double couponDiscount;
    private final double shippingFee;
    private final double finalTotal;
    private final String appliedCouponCode;

    public OrderSummary(double subtotal,
                        double thresholdDiscount,
                        double tierDiscount,
                        double couponDiscount,
                        double shippingFee,
                        double finalTotal,
                        String appliedCouponCode) {
        this.subtotal = subtotal;
        this.thresholdDiscount = thresholdDiscount;
        this.tierDiscount = tierDiscount;
        this.couponDiscount = couponDiscount;
        this.shippingFee = shippingFee;
        this.finalTotal = finalTotal;
        this.appliedCouponCode = appliedCouponCode;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getThresholdDiscount() {
        return thresholdDiscount;
    }

    public double getTierDiscount() {
        return tierDiscount;
    }

    public double getCouponDiscount() {
        return couponDiscount;
    }

    public double getTotalDiscount() {
        return thresholdDiscount + tierDiscount + couponDiscount;
    }

    public double getShippingFee() {
        return shippingFee;
    }

    public double getFinalTotal() {
        return finalTotal;
    }

    public String getAppliedCouponCode() {
        return appliedCouponCode;
    }
}
