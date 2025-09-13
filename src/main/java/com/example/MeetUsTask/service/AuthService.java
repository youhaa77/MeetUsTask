package com.example.MeetUsTask.service;

import com.example.MeetUsTask.config.JwtUtil;
import com.example.MeetUsTask.exception.ForbiddenException;
import com.example.MeetUsTask.exception.NotFoundException;
import com.example.MeetUsTask.exception.UnauthorizedException;
import com.example.MeetUsTask.model.Task;
import com.example.MeetUsTask.model.User;
import com.example.MeetUsTask.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final Set<String> invalidatedTokens = new HashSet<>();


    public String login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new UnauthorizedException("Invalid password");
        }

        return jwtUtil.generateToken(email);
    }

    public void validateTaskOwnership(String token, Task task) {
        if (token == null || !token.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }

        String jwt = token.substring(7);

        if (isTokenInvalidated(jwt)) {
            throw new UnauthorizedException("Token has been logged out");
        }

        String email = jwtUtil.extractEmail(jwt);

        if (!jwtUtil.validateToken(jwt, email)) {
            throw new UnauthorizedException("Invalid or expired token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You are not allowed to access this task");
        }
    }

    public Long getUserIdFromToken(String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }


        String jwt = token.substring(7);

        if (isTokenInvalidated(jwt)) {
            throw new UnauthorizedException("Token has been logged out");
        }

        String email = jwtUtil.extractEmail(jwt);

        if (!jwtUtil.validateToken(jwt, email)) {
            throw new UnauthorizedException("Invalid or expired token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return user.getId();
    }

    public void logout(String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }

        String jwt = token.substring(7);
        invalidatedTokens.add(jwt);
    }


    public boolean isTokenInvalidated(String token) {
        return invalidatedTokens.contains(token);
    }
}
