package com.example.MeetUsTask.dto;


import lombok.Data;

@Data
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private String status;
    private Long userId;
}
