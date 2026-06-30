package com.example.takvimapp.service.impl;

import com.example.takvimapp.dto.request.EventRequest;
import com.example.takvimapp.dto.response.EventResponse;
import com.example.takvimapp.entity.Category;
import com.example.takvimapp.entity.Event;
import com.example.takvimapp.entity.User;
import com.example.takvimapp.exception.ResourceNotFoundException;
import com.example.takvimapp.exception.UnauthorizedAccessException;
import com.example.takvimapp.mapper.EventMapper;
import com.example.takvimapp.repository.CategoryRepository;
import com.example.takvimapp.repository.EventRepository;
import com.example.takvimapp.repository.UserRepository;
import com.example.takvimapp.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EventResponse> findAllByCurrentUser(String username) {
        return eventRepository.findByUser_Username(username)
                .stream()
                .map(EventMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etkinlik bulunamadı: " + id));
        return EventMapper.toResponse(event);
    }

    @Override
    public EventResponse save(EventRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + username));

        Event event = Event.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .startDatetime(request.getStartDatetime())
                .endDatetime(request.getEndDatetime())
                .location(request.getLocation())
                .allDay(request.isAllDay())
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndUser_Username(
                    request.getCategoryId(), username)
                    .orElse(null);
            event.setCategory(category);
        }

        if (request.getReminderMinutesBefore() != null) {
            com.example.takvimapp.entity.Reminder reminder = com.example.takvimapp.entity.Reminder.builder()
                    .event(event)
                    .remindBeforeMinutes(request.getReminderMinutesBefore())
                    .reminderType(com.example.takvimapp.entity.Reminder.ReminderType.IN_APP)
                    .isSent(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            event.getReminders().add(reminder);
        }

        eventRepository.save(event);
        return EventMapper.toResponse(event);
    }

    @Override
    public EventResponse update(Long id, EventRequest request, String username) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etkinlik bulunamadı: " + id));

        checkOwnership(event, username);

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setStartDatetime(request.getStartDatetime());
        event.setEndDatetime(request.getEndDatetime());
        event.setLocation(request.getLocation());
        event.setAllDay(request.isAllDay());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndUser_Username(
                    request.getCategoryId(), username)
                    .orElse(null);
            event.setCategory(category);
        } else {
            event.setCategory(null);
        }

        if (request.getReminderMinutesBefore() != null) {
            event.getReminders().clear();
            com.example.takvimapp.entity.Reminder reminder = com.example.takvimapp.entity.Reminder.builder()
                    .event(event)
                    .remindBeforeMinutes(request.getReminderMinutesBefore())
                    .reminderType(com.example.takvimapp.entity.Reminder.ReminderType.IN_APP)
                    .isSent(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            event.getReminders().add(reminder);
        } else {
            event.getReminders().clear();
        }

        eventRepository.save(event);
        return EventMapper.toResponse(event);
    }

    @Override
    public void delete(Long id, String username) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etkinlik bulunamadı: " + id));

        checkOwnership(event, username);
        eventRepository.delete(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponse> findByDateRange(LocalDateTime start, LocalDateTime end, String username) {
        return eventRepository.findByUser_UsernameAndStartDatetimeBetween(username, start, end)
                .stream()
                .map(EventMapper::toResponse)
                .collect(Collectors.toList());
    }

    private void checkOwnership(Event event, String username) {
        if (!event.getUser().getUsername().equals(username)) {
            throw new UnauthorizedAccessException(
                    "Bu etkinliğe erişim yetkiniz yok.");
        }
    }
}
