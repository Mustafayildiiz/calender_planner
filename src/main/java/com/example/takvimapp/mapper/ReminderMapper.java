package com.example.takvimapp.mapper;

import com.example.takvimapp.dto.response.ReminderResponse;
import com.example.takvimapp.entity.Reminder;

public class ReminderMapper {

    public static ReminderResponse toResponse(Reminder reminder) {
        if (reminder == null) return null;
        ReminderResponse response = new ReminderResponse();
        response.setId(reminder.getId());
        response.setEventId(reminder.getEvent() != null ? reminder.getEvent().getId() : null);
        response.setRemindBeforeMinutes(reminder.getRemindBeforeMinutes());
        response.setReminderType(reminder.getReminderType());
        response.setIsSent(reminder.getIsSent());
        response.setSentAt(reminder.getSentAt());
        response.setCreatedAt(reminder.getCreatedAt());
        return response;
    }
}
