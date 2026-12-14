package com.hnkharade.projects.airBnbApp.controller;

import com.hnkharade.projects.airBnbApp.dto.BookingDto;
import com.hnkharade.projects.airBnbApp.dto.BookingRequest;
import com.hnkharade.projects.airBnbApp.dto.GuestDto;
import com.hnkharade.projects.airBnbApp.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bookings")
public class HotelBookingController {

    private final BookingService bookingService;

    @PostMapping("/init")
    public ResponseEntity<BookingDto> initializeBooking(@RequestBody BookingRequest bookingRequest) {
        return ResponseEntity.ok(bookingService.initializeBooking(bookingRequest));
    }

    @PostMapping("/{bookingId}/addGuests")
    public ResponseEntity<BookingDto> addGuests(@PathVariable Long bookingId, @RequestBody List<GuestDto> guestDtoList) {
        return ResponseEntity.ok(bookingService.addGuests(bookingId, guestDtoList));
    }

    @GetMapping("/{bookingId}/guests")
    public ResponseEntity<List<GuestDto>> getAllGuestsByBookingId(@PathVariable Long bookingId) {
        List<GuestDto> guests = bookingService.getAllGuestsByBookingId(bookingId);
        return ResponseEntity.ok(guests);
    }

    @PutMapping("/{bookingId}/updateGuest/{guestId}")
    public ResponseEntity<Void> updateGuest(@PathVariable Long bookingId, @PathVariable Long guestId, @RequestBody GuestDto guestDto) {
        bookingService.updateGuest(bookingId, guestId, guestDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{bookingId}/deleteGuest/{guestId}")
    public ResponseEntity<Void> deleteGuestByBookingId(@PathVariable Long bookingId, @PathVariable Long guestId) {
        bookingService.deleteGuestByBookingId(bookingId, guestId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/payments")
    public ResponseEntity<Map<String, String>> initiatePayment(@PathVariable Long bookingId) {
        String sessionUrl = bookingService.initiatePayments(bookingId);
        return ResponseEntity.ok(Map.of("sessionUrl", sessionUrl));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/status")
    public ResponseEntity<Map<String, String>> getBookingStatus(@PathVariable Long bookingId) {

        return ResponseEntity.ok(bookingService.getBookingStatus(bookingId));
    }
}
