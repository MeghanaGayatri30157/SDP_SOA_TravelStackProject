package com.travel.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BookingClientConfig {

    @Bean
    public RestClient bookingRestClient(
            @Value("${BOOKING_SERVICE_URL:http://localhost:8082}")
            String bookingServiceUrl) {

        return RestClient.builder()
                .baseUrl(bookingServiceUrl)
                .build();
    }
}
