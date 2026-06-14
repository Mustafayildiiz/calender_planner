package com.example.takvimapp.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class EventResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime startDatetime;
    private LocalDateTime endDatetime;
    private String location;
    private boolean allDay;
    private String categoryName;
    private String categoryColor;
    private Long categoryId;
    private List<ReminderResponse> reminders;
    private Integer reminderMinutesBefore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
