package com.foodorder.app.service;

import com.foodorder.app.dto.auth.AuthResponse;
import com.foodorder.app.dto.auth.LoginRequest;
import com.foodorder.app.dto.auth.RegisterRequest;
import com.foodorder.app.entity.enums.Role;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void registerAndLogin_success() {
        RegisterRequest register = new RegisterRequest(
                "test@example.com", "Password123!", "Test User", null, Role.CUSTOMER);
        AuthResponse registered = authService.register(register);
        assertThat(registered.accessToken()).isNotBlank();
        assertThat(registered.role()).isEqualTo(Role.CUSTOMER);

        AuthResponse login = authService.login(new LoginRequest("test@example.com", "Password123!"));
        assertThat(login.email()).isEqualTo("test@example.com");
    }

    @Test
    void register_duplicateEmail_throws() {
        RegisterRequest register = new RegisterRequest(
                "dup@example.com", "Password123!", "Dup User", null, Role.CUSTOMER);
        authService.register(register);
        assertThatThrownBy(() -> authService.register(register))
                .isInstanceOf(BadRequestException.class);
    }
}
