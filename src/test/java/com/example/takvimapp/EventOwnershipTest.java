package com.example.takvimapp;

import com.example.takvimapp.entity.Event;
import com.example.takvimapp.entity.Reminder;
import com.example.takvimapp.entity.User;
import com.example.takvimapp.repository.EventRepository;
import com.example.takvimapp.repository.ReminderRepository;
import com.example.takvimapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Bir kullanici, baskasinin etkinligini ve hatirlaticilarini goremez ve degistiremez. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventOwnershipTest {

    private static final String TITLE = "Gizli toplanti";

    @Autowired private MockMvc mvc;
    @Autowired private UserRepository users;
    @Autowired private EventRepository events;
    @Autowired private ReminderRepository reminders;

    private Long eventId;
    private Long reminderId;

    @BeforeEach
    void setUp() {
        events.deleteAll();
        users.deleteAll();
        User owner = users.save(newUser("sahip"));
        users.save(newUser("baskasi"));

        LocalDateTime start = LocalDateTime.of(2030, 1, 15, 10, 0);
        Event event = events.save(Event.builder()
                .title(TITLE).startDatetime(start).endDatetime(start.plusHours(1))
                .user(owner).createdAt(LocalDateTime.now()).build());
        eventId = event.getId();
        reminderId = reminders.save(Reminder.builder()
                .event(event).remindBeforeMinutes(10).createdAt(LocalDateTime.now()).build()).getId();
    }

    @Test
    void ownerCanOpenDetailAndEditForm() throws Exception {
        mvc.perform(get("/events/{id}", eventId).with(user("sahip")))
                .andExpect(status().isOk()).andExpect(content().string(containsString(TITLE)));
        mvc.perform(get("/events/{id}/edit", eventId).with(user("sahip")))
                .andExpect(status().isOk()).andExpect(content().string(containsString(TITLE)));
    }

    @Test
    void ownerCanUpdateAndDelete() throws Exception {
        mvc.perform(update("sahip")).andExpect(redirectedUrl("/calendar"));
        assertThat(events.findById(eventId).orElseThrow().getTitle()).isEqualTo("Yeni baslik");

        mvc.perform(post("/events/{id}/delete", eventId).with(user("sahip")).with(csrf()))
                .andExpect(redirectedUrl("/calendar"));
        assertThat(events.existsById(eventId)).isFalse();
    }

    @Test
    void othersCannotOpenDetail() throws Exception {
        mvc.perform(get("/events/{id}", eventId).with(user("baskasi")))
                .andExpect(status().isNotFound()).andExpect(content().string(not(containsString(TITLE))));
    }

    @Test
    void othersCannotOpenEditForm() throws Exception {
        mvc.perform(get("/events/{id}/edit", eventId).with(user("baskasi")))
                .andExpect(status().isNotFound()).andExpect(content().string(not(containsString(TITLE))));
    }

    @Test
    void othersCannotUpdateOrDelete() throws Exception {
        mvc.perform(update("baskasi")).andExpect(status().isNotFound());
        mvc.perform(post("/events/{id}/delete", eventId).with(user("baskasi")).with(csrf()))
                .andExpect(status().isNotFound());
        assertThat(events.findById(eventId).orElseThrow().getTitle()).isEqualTo(TITLE);
    }

    @Test
    void othersCannotTouchReminders() throws Exception {
        mvc.perform(post("/reminders").with(user("baskasi")).with(csrf())
                .param("eventId", eventId.toString()).param("remindBeforeMinutes", "30"));
        mvc.perform(post("/reminders/{id}/delete", reminderId).with(user("baskasi")).with(csrf())
                .param("eventId", eventId.toString()));
        assertThat(reminders.findByEvent_Id(eventId)).extracting(Reminder::getId).containsExactly(reminderId);
    }

    @Test
    void calendarFeedListsOnlyOwnEvents() throws Exception {
        mvc.perform(get("/events/api/list").with(user("sahip")))
                .andExpect(status().isOk()).andExpect(content().string(containsString(TITLE)));
        mvc.perform(get("/events/api/list").with(user("baskasi")))
                .andExpect(status().isOk()).andExpect(content().json("[]", true));
    }

    @Test
    void missingEventLooksTheSameAsSomeoneElses() throws Exception {
        mvc.perform(get("/events/{id}", 999_999L).with(user("baskasi"))).andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder update(String username) {
        return post("/events/{id}/edit", eventId).with(user(username)).with(csrf())
                .param("title", "Yeni baslik")
                .param("startDatetime", "2030-01-15T12:00")
                .param("endDatetime", "2030-01-15T13:00");
    }

    private static User newUser(String username) {
        return User.builder().username(username).fullName(username).email(username + "@example.com")
                .password("test").createdAt(LocalDateTime.now()).build();
    }
}
