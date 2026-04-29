package com.eventmanager.repository;

import com.eventmanager.entity.Registration;
import com.eventmanager.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    /** Find a user's registration for a specific event */
    Optional<Registration> findByUserIdAndEventId(Long userId, Long eventId);

    /** All registrations for a user (for "my registrations" page) */
    List<Registration> findByUserIdOrderByRegisteredAtDesc(Long userId);

    /** All registrations for an event (organizer/admin view) */
    List<Registration> findByEventIdOrderByRegisteredAtAsc(Long eventId);

    /** Count of confirmed registrations for an event */
    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);

    /** Check if a user is already registered for an event */
    boolean existsByUserIdAndEventIdAndStatus(Long userId, Long eventId, RegistrationStatus status);
}
