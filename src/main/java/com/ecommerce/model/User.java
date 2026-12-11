package com.ecommerce.model;

/**
 * Represents a customer account participating in e-commerce checkout.
 */
public class User {

    private final String id;
    private final String name;
    private final int age;
    private final MembershipTier membershipTier;
    private final boolean blacklisted;

    public User(String id, String name, int age, MembershipTier membershipTier, boolean blacklisted) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("User ID must not be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("User name must not be null or blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("User age cannot be negative.");
        }
        if (membershipTier == null) {
            throw new IllegalArgumentException("Membership tier must not be null.");
        }
        this.id = id;
        this.name = name;
        this.age = age;
        this.membershipTier = membershipTier;
        this.blacklisted = blacklisted;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public MembershipTier getMembershipTier() {
        return membershipTier;
    }

    public boolean isBlacklisted() {
        return blacklisted;
    }
}
