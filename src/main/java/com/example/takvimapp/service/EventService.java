package com.example.takvimapp.service;

import com.example.takvimapp.dto.request.EventRequest;
import com.example.takvimapp.dto.response.EventResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface EventService {

    List<EventResponse> findAllByCurrentUser(String username);

    EventResponse findById(Long id, String username);

    EventResponse save(EventRequest request, String username);

    EventResponse update(Long id, EventRequest request, String username);

    void delete(Long id, String username);

    List<EventResponse> findByDateRange(LocalDateTime start, LocalDateTime end, String username);
}
