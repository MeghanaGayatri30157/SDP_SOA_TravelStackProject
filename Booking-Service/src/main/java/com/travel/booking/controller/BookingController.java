package com.travel.booking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.beans.factory.annotation.Value;

import com.travel.booking.dto.LoyaltyResponse;
import com.travel.booking.entity.Booking;
import com.travel.booking.service.BookingService;
import com.travel.booking.service.PackageClient;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final PackageClient packageClient;
    
    @Value("${internal.api.key}")
    private String internalApiKey;

    public BookingController(BookingService bookingService, PackageClient packageClient) {
        this.bookingService = bookingService;
        this.packageClient = packageClient;
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestBody Booking booking,
            @AuthenticationPrincipal Jwt jwt) {

        String username = jwt.getSubject();

        Booking savedBooking = bookingService.createBooking(booking, username);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedBooking);
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getBookings(
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");

        if ("CUSTOMER".equals(role)) {
            String username = jwt.getSubject();

            return ResponseEntity.ok(
                    bookingService.getCustomerBookings(username)
            );
        }

        if ("TRAVEL_COMPANY".equals(role)) {
            String token = jwt.getTokenValue();

            return ResponseEntity.ok(
                    bookingService.getCompanyBookings(token)
            );
        }

        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(
                    bookingService.getAllBookings()
            );
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");

        if ("CUSTOMER".equals(role)) {
            return bookingService
                    .getCustomerBookingById(id, jwt.getSubject())
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }

        if ("TRAVEL_COMPANY".equals(role)) {

            String token = jwt.getTokenValue();

            List<Long> packageIds =
                    packageClient.getPackageIdsOwnedBy(token);

            return bookingService.getBookingById(id)
                    .filter(booking ->
                            packageIds.contains(booking.getPackageId()))
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }

        if ("ADMIN".equals(role)) {
            return bookingService.getBookingById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
    
    @GetMapping("/loyalty")
    public ResponseEntity<LoyaltyResponse> getCustomerLoyalty(
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");

        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String username = jwt.getSubject();

        return ResponseEntity.ok(
                bookingService.getCustomerLoyalty(username)
        );
    }
    
    @PostMapping("/{id}/confirm")
    public ResponseEntity<Booking> confirmBooking(
            @PathVariable Long id,
            @RequestHeader("X-INTERNAL-API-KEY") String apiKey,
            @RequestHeader("X-CUSTOMER-USERNAME") String username) {

        if (!internalApiKey.equals(apiKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return bookingService.confirmBooking(id, username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}