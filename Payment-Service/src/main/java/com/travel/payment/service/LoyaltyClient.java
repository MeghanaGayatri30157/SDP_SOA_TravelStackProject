
package com.travel.payment.service;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Component
public class LoyaltyClient {

    private final RestClient restClient;

    public LoyaltyClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8082")
                .build();
    }

    public LoyaltyResponse getCustomerLoyalty(
            String username, String token) {

        return restClient.get()
                .uri("/bookings/loyalty")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(LoyaltyResponse.class);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LoyaltyResponse(
            long successfulBookings,
            String membershipTier,
            int discountPercentage) {
    }
}
