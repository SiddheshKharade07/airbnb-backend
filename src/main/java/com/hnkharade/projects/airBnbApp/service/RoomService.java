package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.dto.RoomDto;

import java.util.List;

public interface RoomService {

    RoomDto createNewRoom(Long hotelId, RoomDto roomDto);

    List<RoomDto> getAllRoomsInHotel(Long hotelId);

    RoomDto getRoomById(Long roomId);

    void deleteRoomById(Long roomId);

    RoomDto updateByRoomId(Long hotelId, Long roomId, RoomDto roomDto);
}
