package com.travel.booking.dto;

public class LoyaltyResponse {

    private long successfulBookings;
    private String membershipTier;
    private int discountPercentage;

    public LoyaltyResponse(long successfulBookings,
                           String membershipTier,
                           int discountPercentage) {
        this.successfulBookings = successfulBookings;
        this.membershipTier = membershipTier;
        this.discountPercentage = discountPercentage;
    }

    public long getSuccessfulBookings() {
        return successfulBookings;
    }

    public String getMembershipTier() {
        return membershipTier;
    }

    public int getDiscountPercentage() {
        return discountPercentage;
    }
}