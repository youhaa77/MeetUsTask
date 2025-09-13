package com.example.MeetUsTask.controller;

import com.example.MeetUsTask.dto.TaskRequest;
import com.example.MeetUsTask.dto.TaskResponse;
import com.example.MeetUsTask.model.Task;
import com.example.MeetUsTask.service.AuthService;
import com.example.MeetUsTask.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final AuthService authService;

    // --- Create task ---
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody TaskRequest request) {

        Long userId = authService.getUserIdFromToken(token);
        return ResponseEntity.ok(taskService.createTask(userId, request));
    }

    // --- Get all tasks for logged-in user ---
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks(
            @RequestHeader("Authorization") String token) {

        Long userId = authService.getUserIdFromToken(token);
        return ResponseEntity.ok(taskService.getTasksByUser(userId));
    }

    // --- Update task ---
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody TaskRequest request) {

        Task task = taskService.getTaskById(id);
        authService.validateTaskOwnership(token, task);
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    // --- Delete task ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {

        Task task = taskService.getTaskById(id);
        authService.validateTaskOwnership(token, task);
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
