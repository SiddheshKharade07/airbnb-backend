package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.entity.Booking;

public interface CheckoutService {

    String getCheckoutSession(Booking booking, String successUrl, String failureUrl);
}
