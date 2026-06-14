package com.example.takvimapp.service;

import com.example.takvimapp.dto.request.ReminderRequest;
import com.example.takvimapp.dto.response.ReminderResponse;

public interface ReminderService {

    ReminderResponse addReminder(ReminderRequest request, String username);

    void deleteReminder(Long reminderId, String username);
}
