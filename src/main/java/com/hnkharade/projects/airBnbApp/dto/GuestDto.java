package com.hnkharade.projects.airBnbApp.dto;

import com.hnkharade.projects.airBnbApp.entity.User;
import com.hnkharade.projects.airBnbApp.entity.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GuestDto {
    private Long id;

    @NotNull(message = "Guest details are required")
    private User user;

    @NotBlank(message = "Guest name is required")
    private String name;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotNull(message = "Guest age is required")
    private Integer age;
}
