package com.travel.payment.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.travel.payment.entity.Payment;
import com.travel.payment.repository.PaymentRepository;
import com.travel.payment.service.BookingClient;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final BookingClient bookingClient;
	private final LoyaltyClient loyaltyClient;

	public PaymentService(
	        PaymentRepository paymentRepository,
	        BookingClient bookingClient,
	        LoyaltyClient loyaltyClient) {

	    this.paymentRepository = paymentRepository;
	    this.bookingClient = bookingClient;
	    this.loyaltyClient = loyaltyClient;
	}
	
	public Payment createPayment(
	        Payment payment,
	        String username,
	        String token) {

	    payment.setPaymentId(null);
	    payment.setCustomerUsername(username);
	    payment.setStatus("PENDING");

	    // Get customer's loyalty information
	    LoyaltyClient.LoyaltyResponse loyalty =
	            loyaltyClient.getCustomerLoyalty(username, token);

	    // Calculate discounted amount
	    double originalAmount = payment.getAmount();

	    double discount =
	            loyalty.discountPercentage() / 100.0;

	    double discountedAmount =
	            originalAmount * (1 - discount);

	    payment.setAmount(
	            Math.round(discountedAmount * 100.0) / 100.0
	    );

	    return paymentRepository.save(payment);
	}

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getCustomerPayments(String username) {
        return paymentRepository.findByCustomerUsername(username);
    }

    public Optional<Payment> getCustomerPaymentById(
            Long id, String username) {

        return paymentRepository
                .findByPaymentIdAndCustomerUsername(id, username);
    }

    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }
    
    public Payment processPayment(Long paymentId, String username) {

        Payment payment = paymentRepository
                .findByPaymentIdAndCustomerUsername(paymentId, username)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        if (!"PENDING".equals(payment.getStatus())) {
            throw new RuntimeException("Payment already processed");
        }

        // Confirm the booking first
        bookingClient.confirmBooking(
                payment.getBookingId(),
                username
        );

        // Mark payment successful only after booking confirmation
        payment.setStatus("SUCCESS");

        return paymentRepository.save(payment);
    }
}