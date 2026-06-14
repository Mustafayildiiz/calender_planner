package com.example.takvimapp.service.impl;

import com.example.takvimapp.dto.request.ReminderRequest;
import com.example.takvimapp.dto.response.ReminderResponse;
import com.example.takvimapp.entity.Event;
import com.example.takvimapp.entity.Reminder;
import com.example.takvimapp.exception.BusinessException;
import com.example.takvimapp.exception.ResourceNotFoundException;
import com.example.takvimapp.exception.UnauthorizedAccessException;
import com.example.takvimapp.mapper.ReminderMapper;
import com.example.takvimapp.repository.EventRepository;
import com.example.takvimapp.repository.ReminderRepository;
import com.example.takvimapp.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class ReminderServiceImpl implements ReminderService {

    private final ReminderRepository reminderRepository;
    private final EventRepository eventRepository;

    @Override
    public ReminderResponse addReminder(ReminderRequest request, String username) {
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Etkinlik bulunamadi: " + request.getEventId()));

        // Sahiplik kontrolu
        if (!event.getUser().getUsername().equals(username)) {
            throw new UnauthorizedAccessException("Bu etkinlige erisim yetkiniz yok.");
        }

        // Ayni etkinlige ayni dakika tekrari kontrolu
        if (reminderRepository.existsByEventAndRemindBeforeMinutes(
                event, request.getRemindBeforeMinutes())) {
            throw new BusinessException("Bu etkinlik icin " + request.getRemindBeforeMinutes()
                    + " dakika oncesi hatirlatici zaten mevcut.");
        }

        Reminder reminder = Reminder.builder()
                .event(event)
                .remindBeforeMinutes(request.getRemindBeforeMinutes())
                .reminderType(request.getReminderType() != null
                        ? request.getReminderType()
                        : Reminder.ReminderType.IN_APP)
                .isSent(false)
                .createdAt(LocalDateTime.now())
                .build();

        reminderRepository.save(reminder);
        return ReminderMapper.toResponse(reminder);
    }

    @Override
    public void deleteReminder(Long reminderId, String username) {
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hatirlatici bulunamadi: " + reminderId));

        // Sahiplik kontrolu (event sahibi mi?)
        if (!reminder.getEvent().getUser().getUsername().equals(username)) {
            throw new UnauthorizedAccessException("Bu hatirlaticiya erisim yetkiniz yok.");
        }

        reminderRepository.delete(reminder);
    }
}
