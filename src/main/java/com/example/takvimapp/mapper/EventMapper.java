package com.example.takvimapp.mapper;

import com.example.takvimapp.dto.response.EventResponse;
import com.example.takvimapp.entity.Event;

import java.util.stream.Collectors;

public class EventMapper {

    public static EventResponse toResponse(Event event) {
        if (event == null) return null;
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setStartDatetime(event.getStartDatetime());
        response.setEndDatetime(event.getEndDatetime());
        response.setLocation(event.getLocation());
        response.setAllDay(event.getAllDay() != null && event.getAllDay());
        response.setCreatedAt(event.getCreatedAt());
        response.setUpdatedAt(event.getUpdatedAt());

        if (event.getCategory() != null) {
            response.setCategoryName(event.getCategory().getName());
            response.setCategoryColor(event.getCategory().getColor());
            response.setCategoryId(event.getCategory().getId());
        }

        if (event.getReminders() != null && !event.getReminders().isEmpty()) {
            response.setReminders(
                event.getReminders().stream()
                    .map(ReminderMapper::toResponse)
                    .collect(Collectors.toList())
            );
            response.setReminderMinutesBefore(event.getReminders().get(0).getRemindBeforeMinutes());
        }

        return response;
    }
}
