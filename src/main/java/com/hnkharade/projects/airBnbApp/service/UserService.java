package com.hnkharade.projects.airBnbApp.service;

import com.hnkharade.projects.airBnbApp.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    User getUserById(Long userId);
}
