package com.example.takvimapp.controller;

import com.example.takvimapp.dto.request.ReminderRequest;
import com.example.takvimapp.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    public String addReminder(@ModelAttribute ReminderRequest request,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        try {
            reminderService.addReminder(request, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Hatirlatici basariyla eklendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/events/" + request.getEventId();
    }

    @PostMapping("/{id}/delete")
    public String deleteReminder(@PathVariable Long id,
                                 @RequestParam Long eventId,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        try {
            reminderService.deleteReminder(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Hatirlatici silindi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/events/" + eventId;
    }
}
