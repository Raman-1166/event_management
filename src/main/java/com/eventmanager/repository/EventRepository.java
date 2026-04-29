package com.eventmanager.repository;

import com.eventmanager.entity.Event;
import com.eventmanager.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    /** Public listing — only APPROVED events, optional date + location filters */
    @Query("""
            SELECT e FROM Event e
            WHERE e.status = 'APPROVED'
              AND (:date IS NULL OR e.date = :date)
              AND (:location IS NULL OR LOWER(e.location) LIKE LOWER(CONCAT('%', :location, '%')))
            ORDER BY e.date ASC, e.time ASC
            """)
    List<Event> findApprovedEvents(
            @Param("date") LocalDate date,
            @Param("location") String location
    );

    /** All events created by a specific organizer */
    List<Event> findByOrganizerId(Long organizerId);

    /** All events regardless of status (admin use) */
    List<Event> findAllByOrderByCreatedAtDesc();

    /** Events with a specific status */
    List<Event> findByStatus(EventStatus status);
}
