package com.hnkharade.projects.airBnbApp.security;

import com.hnkharade.projects.airBnbApp.dto.LoginRequestDto;
import com.hnkharade.projects.airBnbApp.dto.SignupRequestDto;
import com.hnkharade.projects.airBnbApp.dto.UserDto;
import com.hnkharade.projects.airBnbApp.entity.User;
import com.hnkharade.projects.airBnbApp.entity.enums.Role;
import com.hnkharade.projects.airBnbApp.exception.ResourceNotFoundException;
import com.hnkharade.projects.airBnbApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final JWTService jwtService;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public UserDto signUp(SignupRequestDto signupRequestDto) {
        User user = userRepository.findByEmail(signupRequestDto.getEmail()).orElse(null);

        if (user != null) {
            throw new IllegalStateException("User exits with email: " + signupRequestDto.getEmail());
        }

        user = modelMapper.map(signupRequestDto, User.class);
        user.setRoles(Set.of(Role.GUEST));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user = userRepository.save(user);

        return modelMapper.map(user, UserDto.class);
    }

    public String[] login(LoginRequestDto loginRequestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(), loginRequestDto.getPassword())
        );

        User user = (User) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new String[]{accessToken, refreshToken};
    }

    public String refreshToken(String refreshToken) {
        Long id = jwtService.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        return jwtService.generateAccessToken(user);
    }
}
