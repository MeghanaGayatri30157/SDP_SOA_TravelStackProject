package com.travel.booking.service;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import com.travel.booking.service.PackageClient;
import org.springframework.stereotype.Service;

import com.travel.booking.dto.LoyaltyResponse;
import com.travel.booking.entity.Booking;
import com.travel.booking.repository.BookingRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PackageClient packageClient;
    public BookingService(
            BookingRepository bookingRepository,
            PackageClient packageClient) {

        this.bookingRepository = bookingRepository;
        this.packageClient = packageClient;
    }

    public Booking createBooking(Booking booking, String username) {
        booking.setBookingId(null);
        booking.setCustomerUsername(username);
        booking.setStatus("PENDING");

        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getCustomerBookings(String username) {
        return bookingRepository.findByCustomerUsername(username);
    }

    public Optional<Booking> getCustomerBookingById(Long id, String username) {
        return bookingRepository.findByBookingIdAndCustomerUsername(id, username);
    }

    public List<Booking> getBookingsByPackageId(Long packageId) {
        return bookingRepository.findByPackageId(packageId);
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }
    
    public List<Booking> getCompanyBookings(String token) {

        List<Long> packageIds =
                packageClient.getPackageIdsOwnedBy(token);

        List<Booking> companyBookings = new ArrayList<>();

        for (Long packageId : packageIds) {
            companyBookings.addAll(
                    bookingRepository.findByPackageId(packageId)
            );
        }

        return companyBookings;
    }
    
    public long getSuccessfulBookingCount(String username) {
        return bookingRepository.countByCustomerUsernameAndStatus(
                username,
                "CONFIRMED"
        );
    }
    
    public LoyaltyResponse getCustomerLoyalty(String username) {

        long count = getSuccessfulBookingCount(username);

        if (count >= 7) {
            return new LoyaltyResponse(count, "GOLD", 10);
        } 
        else if (count >= 3) {
            return new LoyaltyResponse(count, "SILVER", 5);
        } 
        else {
            return new LoyaltyResponse(count, "BRONZE", 0);
        }
    }
    
    public Optional<Booking> confirmBooking(
            Long bookingId, String username) {

        Optional<Booking> booking =
                bookingRepository.findByBookingIdAndCustomerUsername(
                        bookingId, username);

        if (booking.isEmpty()) {
            return Optional.empty();
        }

        Booking existingBooking = booking.get();

        if (!"PENDING".equals(existingBooking.getStatus())) {
            return Optional.empty();
        }

        existingBooking.setStatus("CONFIRMED");

        return Optional.of(bookingRepository.save(existingBooking));
    }
}