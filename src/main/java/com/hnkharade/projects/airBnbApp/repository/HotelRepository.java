package com.hnkharade.projects.airBnbApp.repository;

import com.hnkharade.projects.airBnbApp.entity.Hotel;
import com.hnkharade.projects.airBnbApp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByOwner(User user);
}
