package com.hnkharade.projects.airBnbApp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomDto {

    private Long id;

    @NotBlank(message = "Room type is required")
    private String type;

    private String[] photos;

    private String[] amenities;

    @NotNull(message = "Room price is required")
    @Positive(message = "Room price must be greater than zero")
    private BigDecimal basePrice;

    @NotNull(message = "Room count is required")
    @Positive(message = "Room count must be greater than zero")
    private Integer totalCount;

    @NotNull(message = "Room capacity is required")
    @Positive(message = "Room capacity must be greater than zero")
    private Integer capacity;
}
