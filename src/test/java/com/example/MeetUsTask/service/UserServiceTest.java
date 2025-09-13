package com.example.MeetUsTask.service;

import com.example.MeetUsTask.dto.UserRegisterRequest;
import com.example.MeetUsTask.model.User;
import com.example.MeetUsTask.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerSuccess() {
        UserRegisterRequest request = new UserRegisterRequest();
        request.setEmail("test@example.com");
        request.setName("John");
        request.setPassword("password");

        User savedUser = User.builder().id(1L).email(request.getEmail()).name(request.getName()).password("hashed").build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        var response = userService.register(request);

        assertEquals(1L, response.getId());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("John", response.getName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerFailsWhenRepositoryThrows() {
        UserRegisterRequest request = new UserRegisterRequest();
        request.setEmail("test@example.com");
        request.setName("John");
        request.setPassword("password");

        when(userRepository.save(any(User.class))).thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.register(request));
        assertEquals("DB error", ex.getMessage());
    }
}
