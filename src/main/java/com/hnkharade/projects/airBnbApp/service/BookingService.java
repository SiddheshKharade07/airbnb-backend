package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.dto.BookingDto;
import com.hnkharade.projects.airBnbApp.dto.BookingRequest;
import com.hnkharade.projects.airBnbApp.dto.GuestDto;

import java.util.List;

public interface BookingService {
    BookingDto initializeBooking(BookingRequest bookingRequest);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);
}
