package com.foodorder.app.service;

import com.foodorder.app.config.JwtProperties;
import com.foodorder.app.dto.auth.AuthResponse;
import com.foodorder.app.dto.auth.LoginRequest;
import com.foodorder.app.dto.auth.RegisterRequest;
import com.foodorder.app.entity.User;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.UnauthorizedException;
import com.foodorder.app.repository.UserRepository;
import com.foodorder.app.security.CustomUserDetails;
import com.foodorder.app.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already registered");
        }
        if (request.role() == null) {
            throw new BadRequestException("Role is required");
        }
        User user = User.builder()
                .email(request.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .phone(request.phone())
                .role(request.role())
                .active(true)
                .build();
        user = userRepository.save(user);
        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
        return AuthResponse.of(token, jwtProperties.getExpirationMs(), user.getId(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().toLowerCase().trim(), request.password()));
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
            String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
            return AuthResponse.of(token, jwtProperties.getExpirationMs(), user.getId(), user.getEmail(), user.getRole());
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid email or password");
        }
    }
}
