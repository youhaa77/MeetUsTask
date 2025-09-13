package com.example.MeetUsTask.service;

import com.example.MeetUsTask.config.JwtUtil;
import com.example.MeetUsTask.model.User;
import com.example.MeetUsTask.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;


    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void loginSuccess() {
        User user = User.builder().email("test@example.com").password("$2a$10$hashed").build();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken("test@example.com")).thenReturn("token123");

        String token = authService.login("test@example.com", "password");

        assertEquals("token123", token);
    }

    @Test
    void loginFailsWrongPassword() {
        User user = User.builder().email("test@example.com").password("$2a$10$hashed").build();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login("test@example.com", "wrong"));
        assertEquals("Invalid password", ex.getMessage());
    }

    @Test
    void loginFailsUserNotFound() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login("test@example.com", "password"));
        assertEquals("User not found", ex.getMessage());
    }
}
