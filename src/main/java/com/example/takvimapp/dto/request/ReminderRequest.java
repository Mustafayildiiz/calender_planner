package com.example.takvimapp.dto.request;

import com.example.takvimapp.entity.Reminder;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReminderRequest {

    @NotNull(message = "Etkinlik ID zorunludur")
    private Long eventId;

    @NotNull(message = "Hatirlama suresi zorunludur")
    private Integer remindBeforeMinutes;

    private Reminder.ReminderType reminderType = Reminder.ReminderType.IN_APP;
}
