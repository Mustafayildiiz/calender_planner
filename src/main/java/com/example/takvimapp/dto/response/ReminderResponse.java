package com.example.takvimapp.dto.response;

import com.example.takvimapp.entity.Reminder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReminderResponse {

    private Long id;
    private Long eventId;
    private Integer remindBeforeMinutes;
    private Reminder.ReminderType reminderType;
    private Boolean isSent;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;

    public String getRemindBeforeLabel() {
        if (remindBeforeMinutes == null) return "";
        return switch (remindBeforeMinutes) {
            case 5    -> "5 dakika once";
            case 15   -> "15 dakika once";
            case 30   -> "30 dakika once";
            case 60   -> "1 saat once";
            case 1440 -> "1 gun once";
            default   -> remindBeforeMinutes + " dakika once";
        };
    }
}
