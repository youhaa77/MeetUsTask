package com.example.MeetUsTask.service;

import com.example.MeetUsTask.dto.TaskRequest;
import com.example.MeetUsTask.model.Task;
import com.example.MeetUsTask.model.User;
import com.example.MeetUsTask.repository.TaskRepository;
import com.example.MeetUsTask.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createTaskSuccess() {
        User user = User.builder().id(1L).build();
        TaskRequest request = new TaskRequest();
        request.setTitle("Title");
        request.setDescription("Desc");
        request.setStatus("open");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = taskService.createTask(1L, request);

        assertEquals("Title", response.getTitle());
        assertEquals(1L, response.getUserId());
    }

    @Test
    void createTaskFailsUserNotFound() {
        TaskRequest request = new TaskRequest();
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> taskService.createTask(1L, request));
        assertEquals("User not found", ex.getMessage());
    }
}
