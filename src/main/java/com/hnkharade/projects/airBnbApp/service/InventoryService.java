package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.dto.HotelDto;
import com.hnkharade.projects.airBnbApp.dto.HotelPriceDto;
import com.hnkharade.projects.airBnbApp.dto.HotelSearchRequest;
import com.hnkharade.projects.airBnbApp.entity.Room;
import org.springframework.data.domain.Page;

public interface InventoryService {

    void initializeInventoryForAYear(Room room);

    void deleteAllInventories(Room room);

    Page<HotelPriceDto> searchHotels(HotelSearchRequest hotelSearchRequest);
}
