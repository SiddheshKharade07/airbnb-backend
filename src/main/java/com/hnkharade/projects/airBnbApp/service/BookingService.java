package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.dto.BookingDto;
import com.hnkharade.projects.airBnbApp.dto.BookingRequest;
import com.hnkharade.projects.airBnbApp.dto.GuestDto;
import com.hnkharade.projects.airBnbApp.dto.HotelReportDto;
import com.stripe.model.Event;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface BookingService {
    BookingDto initializeBooking(BookingRequest bookingRequest);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);

    String initiatePayments(Long bookingId);

    void capturePayments(Event event);

    void cancelBooking(Long bookingId);

    Map<String, String> getBookingStatus(Long bookingId);

    List<BookingDto> getAllBookingsByHotelId(Long hotelId);

    HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate);

    List<BookingDto> getMyBookings();

    List<GuestDto> getAllGuestsByBookingId(Long bookingId);

    void updateGuest(Long bookingId, Long guestId, GuestDto guestDto);

    void deleteGuestByBookingId(Long bookingId, Long guestId);
}
