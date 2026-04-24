package com.walkingbuddy.user_service.service;

import com.walkingbuddy.user_service.dto.LoginRequest;
import com.walkingbuddy.user_service.dto.RegisterRequest;
import com.walkingbuddy.user_service.dto.UserResponse;
import com.walkingbuddy.user_service.entity.User;
import com.walkingbuddy.user_service.exception.InvalidCredentialsException;
import com.walkingbuddy.user_service.exception.UserAlreadyExistsException;
import com.walkingbuddy.user_service.repository.UserRepository;
import com.walkingbuddy.user_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(
                    "User with email " + request.getEmail() + " already exists"
            );
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(hashedPassword)
                .phoneNumber(request.getPhoneNumber())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .status(User.UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);

        return UserResponse.from(savedUser);
    }

    public UserResponse loginUser(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getId());

        UserResponse response = UserResponse.from(user);
        response.setToken(token);

        return response;
    }

    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateLocation(Long userId, Double latitude, Double longitude) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        user.setLatitude(latitude);
        user.setLongitude(longitude);

        User updatedUser = userRepository.save(user);
        return UserResponse.from(updatedUser);
    }
}
