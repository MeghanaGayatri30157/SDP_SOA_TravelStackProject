package com.travel.booking.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class PackageClientConfig {

    @Bean
    public RestClient packageRestClient(
            @Value("${PACKAGE_SERVICE_URL:http://localhost:8081}")
            String packageServiceUrl) {

        return RestClient.builder()
                .baseUrl(packageServiceUrl)
                .build();
    }
}
