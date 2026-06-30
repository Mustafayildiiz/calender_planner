package com.example.takvimapp.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class EventRequest {

    @NotBlank(message = "Etkinlik başlığı zorunludur")
    private String title;

    private String description;

    @NotNull(message = "Başlangıç tarihi zorunludur")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startDatetime;

    @NotNull(message = "Bitiş tarihi zorunludur")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endDatetime;

    private String location;

    private boolean allDay;

    private Long categoryId;

    private Integer reminderMinutesBefore;
}
