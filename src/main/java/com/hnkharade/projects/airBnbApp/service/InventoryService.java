package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.dto.HotelPriceDto;
import com.hnkharade.projects.airBnbApp.dto.HotelSearchRequest;
import com.hnkharade.projects.airBnbApp.dto.InventoryDto;
import com.hnkharade.projects.airBnbApp.dto.UpdateInventoryRequestDto;
import com.hnkharade.projects.airBnbApp.entity.Inventory;
import com.hnkharade.projects.airBnbApp.entity.Room;
import org.springframework.data.domain.Page;

import java.util.List;

public interface InventoryService {

    void initializeInventoryForAYear(Room room);

    void deleteAllInventories(Room room);

    Page<HotelPriceDto> searchHotels(HotelSearchRequest hotelSearchRequest);

    List<InventoryDto> getAllInventoryByRoomId(Long roomId);

    void updateInventory(Long roomId, UpdateInventoryRequestDto updateInventoryRequestDto);
}
