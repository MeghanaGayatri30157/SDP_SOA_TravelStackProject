package com.travel.payment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.travel.payment.entity.Payment;
import com.travel.payment.service.PaymentService;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }


@PostMapping
public ResponseEntity<Payment> createPayment(
        @RequestBody Payment payment,
        @AuthenticationPrincipal Jwt jwt) {

    String username = jwt.getSubject();
    String token = jwt.getTokenValue();

    Payment savedPayment =
            paymentService.createPayment(payment, username, token);

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(savedPayment);
}


    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments(
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");

        if ("CUSTOMER".equals(role)) {
            String username = jwt.getSubject();

            return ResponseEntity.ok(
                    paymentService.getCustomerPayments(username)
            );
        }

        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(
                    paymentService.getAllPayments()
            );
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");

        if ("CUSTOMER".equals(role)) {
            String username = jwt.getSubject();

            return paymentService
                    .getCustomerPaymentById(id, username)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }

        if ("ADMIN".equals(role)) {
            return paymentService.getPaymentById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
    
    @PostMapping("/{id}/process")
    public ResponseEntity<Payment> processPayment(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String role = jwt.getClaimAsString("role");

        if (!"CUSTOMER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Payment payment = paymentService.processPayment(
                id,
                jwt.getSubject()
        );

        return ResponseEntity.ok(payment);
    }
}