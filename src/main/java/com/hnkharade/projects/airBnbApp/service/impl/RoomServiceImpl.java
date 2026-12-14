package com.hnkharade.projects.airBnbApp.service.impl;

import com.hnkharade.projects.airBnbApp.dto.RoomDto;
import com.hnkharade.projects.airBnbApp.entity.Hotel;
import com.hnkharade.projects.airBnbApp.entity.Room;
import com.hnkharade.projects.airBnbApp.entity.User;
import com.hnkharade.projects.airBnbApp.exception.ResourceNotFoundException;
import com.hnkharade.projects.airBnbApp.exception.UnAuthorizedException;
import com.hnkharade.projects.airBnbApp.repository.HotelRepository;
import com.hnkharade.projects.airBnbApp.repository.RoomRepository;
import com.hnkharade.projects.airBnbApp.service.InventoryService;
import com.hnkharade.projects.airBnbApp.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.hnkharade.projects.airBnbApp.util.AppUtils.getCurrentUser;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final InventoryService inventoryService;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;

    @Override
    public RoomDto createNewRoom(Long hotelId, RoomDto roomDto) {
        log.info("Creating a new room in hotel with ID: {}", hotelId);
        User user = getCurrentUser();
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        if (!hotel.getOwner().equals(user)) {
            throw new UnAuthorizedException("This getCurrentUser does not own this hotel with hotelID: " + hotelId);
        }

        Room room = modelMapper.map(roomDto, Room.class);
        room.setHotel(hotel);
        room = roomRepository.save(room);

        if (hotel.getActive()) {
            inventoryService.initializeInventoryForAYear(room);
        }
        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    public List<RoomDto> getAllRoomsInHotel(Long hotelId) {
        log.info("Getting all rooms in hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: {}" + hotelId));
        List<RoomDto> rooms = hotel.getRooms().stream()
                .map(room -> modelMapper.map(room, RoomDto.class))
                .toList();

        return rooms;
    }

    @Override
    public RoomDto getRoomById(Long roomId) {
        log.info("Getting the room with ID: {}", roomId);
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    @Transactional
    public void deleteRoomById(Long roomId) {
        log.info("Deleting the room with ID: {}", roomId);
        User user = getCurrentUser();
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));

        if (!room.getHotel().getOwner().equals(user)) {
            throw new UnAuthorizedException("This getCurrentUser does not own this hotel with hotelID: " + room.getHotel().getId());
        }

        inventoryService.deleteAllInventories(room);
        roomRepository.deleteById(roomId);
    }

    @Override
    @Transactional
    public RoomDto updateByRoomId(Long hotelId, Long roomId, RoomDto roomDto) {
        log.info("Updating the room with Room ID: {}", roomId);
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
        User user = getCurrentUser();

        if(!room.getHotel().getOwner().equals(user)) {
            throw new UnAuthorizedException("You are not owner of the Hotel with ID: " + room.getHotel().getId());
        }

        modelMapper.map(roomDto, room);
        room.setId(roomId);

        // TODO: If price or inventory is updated, then update the inventory for this room
        room = roomRepository.save(room);

        return modelMapper.map(room, RoomDto.class);
    }
}
