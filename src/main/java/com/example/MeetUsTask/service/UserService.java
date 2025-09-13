package com.example.MeetUsTask.service;

import com.example.MeetUsTask.dto.UserRegisterRequest;
import com.example.MeetUsTask.dto.UserResponse;
import com.example.MeetUsTask.exception.NotFoundException;
import com.example.MeetUsTask.model.User;
import com.example.MeetUsTask.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserResponse register(UserRegisterRequest request) {
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .email(request.getEmail())
                .password(hashedPassword)
                .name(request.getName())
                .build();

        User saved = userRepository.save(user);

        UserResponse response = new UserResponse();
        response.setId(saved.getId());
        response.setEmail(saved.getEmail());
        response.setName(saved.getName());

        return response;
    }
}
