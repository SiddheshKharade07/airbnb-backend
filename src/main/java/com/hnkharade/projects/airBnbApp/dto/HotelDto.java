package com.hnkharade.projects.airBnbApp.dto;

import com.hnkharade.projects.airBnbApp.entity.HotelContactInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HotelDto {

    private Long id;

    @NotBlank(message = "Hotel name is required")
    private String name;

    @NotBlank(message = "Hotel location is required")
    private String city;

    private String[] photos;
    private String[] amenities;
    private HotelContactInfo contactInfo;

    @NotNull(message = "Active status is required")
    private Boolean active;
}
