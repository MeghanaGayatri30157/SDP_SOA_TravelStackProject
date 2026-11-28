package com.travel.payment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BookingClient {

    private final RestClient bookingRestClient;

    @Value("${internal.api.key}")
    private String internalApiKey;

    public BookingClient(RestClient bookingRestClient) {
        this.bookingRestClient = bookingRestClient;
    }

    public void confirmBooking(Long bookingId, String username) {

        bookingRestClient.post()
                .uri("/bookings/{id}/confirm", bookingId)
                .header("X-INTERNAL-API-KEY", internalApiKey)
                .header("X-CUSTOMER-USERNAME", username)
                .retrieve()
                .toBodilessEntity();
    }
}