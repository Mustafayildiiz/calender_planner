package com.example.takvimapp.controller;

import com.example.takvimapp.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CategoryService categoryService;

    @GetMapping
    public String showCalendar(Model model, Principal principal) {
        String username = principal.getName();
        model.addAttribute("categories", categoryService.findAllByCurrentUser(username));
        model.addAttribute("username", username);
        return "calendar/index";
    }
}
