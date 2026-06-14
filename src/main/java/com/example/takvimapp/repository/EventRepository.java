package com.example.takvimapp.repository;

import com.example.takvimapp.entity.Event;
import com.example.takvimapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByUser(User user);

    List<Event> findByUser_Username(String username);

    List<Event> findByUser_UsernameAndStartDatetimeBetween(
            String username, LocalDateTime start, LocalDateTime end);

    List<Event> findByUserAndStartDatetimeBetween(
            User user, LocalDateTime start, LocalDateTime end);
}
