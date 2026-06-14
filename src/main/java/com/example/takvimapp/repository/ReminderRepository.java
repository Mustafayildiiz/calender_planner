package com.example.takvimapp.repository;

import com.example.takvimapp.entity.Event;
import com.example.takvimapp.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByEvent(Event event);

    List<Reminder> findByEvent_Id(Long eventId);

    boolean existsByEventAndRemindBeforeMinutes(Event event, Integer remindBeforeMinutes);
}
