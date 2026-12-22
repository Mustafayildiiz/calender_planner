package com.example.takvimapp.controller;

import com.example.takvimapp.dto.request.EventRequest;
import com.example.takvimapp.dto.response.CategoryResponse;
import com.example.takvimapp.dto.response.EventResponse;
import com.example.takvimapp.service.CategoryService;
import com.example.takvimapp.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final CategoryService categoryService;

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) String start,
                                 @RequestParam(required = false) String end,
                                 Model model,
                                 Principal principal) {
        EventRequest eventRequest = new EventRequest();
        
        if (start != null && !start.isEmpty()) {
            try {
                if (start.contains("T")) {
                    eventRequest.setStartDatetime(LocalDateTime.parse(start.substring(0, 16)));
                } else {
                    eventRequest.setStartDatetime(LocalDateTime.parse(start + "T09:00"));
                }
            } catch (Exception ignored) {}
        }
        
        if (end != null && !end.isEmpty()) {
            try {
                if (end.contains("T")) {
                    eventRequest.setEndDatetime(LocalDateTime.parse(end.substring(0, 16)));
                } else {
                    eventRequest.setEndDatetime(LocalDateTime.parse(end + "T10:00"));
                }
            } catch (Exception ignored) {}
        } else if (eventRequest.getStartDatetime() != null) {
            eventRequest.setEndDatetime(eventRequest.getStartDatetime().plusHours(1));
        }
        List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());
        model.addAttribute("eventRequest", eventRequest);
        model.addAttribute("categories", categories);
        model.addAttribute("isEdit", false);
        return "event/form";
    }

    @PostMapping
    public String createEvent(@Valid @ModelAttribute("eventRequest") EventRequest request,
                              BindingResult bindingResult,
                              Model model,
                              Principal principal) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllByCurrentUser(principal.getName()));
            model.addAttribute("isEdit", false);
            return "event/form";
        }
        eventService.save(request, principal.getName());
        return "redirect:/calendar";
    }

    @GetMapping("/{id}")
    public String showEventDetail(@PathVariable Long id, Model model, Principal principal) {
        EventResponse event = eventService.findById(id, principal.getName());
        List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());
        model.addAttribute("event", event);
        model.addAttribute("categories", categories);
        return "event/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        EventResponse event = eventService.findById(id, principal.getName());
        List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());

        EventRequest request = new EventRequest();
        request.setTitle(event.getTitle());
        request.setDescription(event.getDescription());
        request.setStartDatetime(event.getStartDatetime());
        request.setEndDatetime(event.getEndDatetime());
        request.setLocation(event.getLocation());
        request.setAllDay(event.isAllDay());
        request.setCategoryId(event.getCategoryId());
        // Since EventResponse doesn't have reminderMinutesBefore right now, we need to add it to EventResponse first or fetch it from service.
        // Actually I'll modify EventMapper to include it in EventResponse.
        // For now let's assume it's added.
        request.setReminderMinutesBefore(event.getReminderMinutesBefore());

        model.addAttribute("eventRequest", request);
        model.addAttribute("categories", categories);
        model.addAttribute("eventId", id);
        model.addAttribute("isEdit", true);
        return "event/form";
    }

    @PostMapping("/{id}/edit")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("eventRequest") EventRequest request,
                              BindingResult bindingResult,
                              Model model,
                              Principal principal) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllByCurrentUser(principal.getName()));
            model.addAttribute("eventId", id);
            model.addAttribute("isEdit", true);
            return "event/form";
        }
        eventService.update(id, request, principal.getName());
        return "redirect:/calendar";
    }

    @PostMapping("/{id}/delete")
    public String deleteEvent(@PathVariable Long id, Principal principal) {
        eventService.delete(id, principal.getName());
        return "redirect:/calendar";
    }

    @GetMapping("/api/list")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getEventsForCalendar(Principal principal) {
        List<EventResponse> events = eventService.findAllByCurrentUser(principal.getName());

        List<Map<String, Object>> calendarEvents = events.stream().map(event -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", event.getId());
            map.put("title", event.getTitle());
            map.put("start", event.getStartDatetime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            map.put("end", event.getEndDatetime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            map.put("allDay", event.isAllDay());
            map.put("color", event.getCategoryColor() != null ? event.getCategoryColor() : "#6366f1");
            map.put("extendedProps", Map.of(
                "description", event.getDescription() != null ? event.getDescription() : "",
                "location", event.getLocation() != null ? event.getLocation() : "",
                "categoryName", event.getCategoryName() != null ? event.getCategoryName() : "",
                "reminders", event.getReminders() != null ? event.getReminders() : List.of()
            ));
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(calendarEvents);
    }
}
