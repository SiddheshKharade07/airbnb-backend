package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.dto.ProfileUpdateRequestDto;
import com.hnkharade.projects.airBnbApp.dto.UserDto;
import com.hnkharade.projects.airBnbApp.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    User getUserById(Long userId);

    void updateProfile(ProfileUpdateRequestDto profileUpdateRequestDto);

    UserDto getProfile();
}
