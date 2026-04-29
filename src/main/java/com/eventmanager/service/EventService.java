package com.eventmanager.service;

import com.eventmanager.dto.request.EventRequest;
import com.eventmanager.dto.response.EventResponse;
import com.eventmanager.entity.Event;
import com.eventmanager.entity.User;
import com.eventmanager.enums.EventStatus;
import com.eventmanager.exception.ResourceNotFoundException;
import com.eventmanager.exception.UnauthorizedException;
import com.eventmanager.repository.EventRepository;
import com.eventmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    public List<EventResponse> getPublicEvents(LocalDate date, String location) {
        return eventRepository.findApprovedEvents(date, location)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public EventResponse getEvent(Long id) {
        Event event = getEventEntity(id);
        
        // Only allow viewing if approved, or if requested by the organizer or an admin
        String currentUserEmail = getCurrentUserEmail();
        User currentUser = currentUserEmail.equals("anonymousUser") ? null : userRepository.findByEmail(currentUserEmail).orElse(null);
        
        boolean isAdmin = currentUser != null && currentUser.getRole().name().equals("ADMIN");
        boolean isOrganizer = currentUser != null && event.getOrganizer().getId().equals(currentUser.getId());
        
        if (event.getStatus() != EventStatus.APPROVED && !isAdmin && !isOrganizer) {
             throw new UnauthorizedException("You do not have permission to view this event.");
        }

        return mapToResponse(event);
    }

    @Transactional
    public EventResponse createEvent(EventRequest request) {
        User organizer = getCurrentUser();

        Event event = Event.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .date(request.getDate())
                .time(request.getTime())
                .location(request.getLocation())
                .capacity(request.getCapacity())
                .organizer(organizer)
                .status(EventStatus.PENDING) // Needs admin approval
                .build();

        return mapToResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request) {
        Event event = getEventEntity(id);
        verifyOwnershipOrAdmin(event);

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setDate(request.getDate());
        event.setTime(request.getTime());
        event.setLocation(request.getLocation());
        
        if (request.getCapacity() < event.getRegisteredCount()) {
            throw new IllegalArgumentException("Cannot reduce capacity below current registered count");
        }
        event.setCapacity(request.getCapacity());

        return mapToResponse(eventRepository.save(event));
    }

    @Transactional
    public void deleteEvent(Long id) {
        Event event = getEventEntity(id);
        verifyOwnershipOrAdmin(event);
        
        // Instead of hard delete, we could mark as CANCELLED
        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
    }

    // --- Helpers ---

    public Event getEventEntity(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
    }

    private User getCurrentUser() {
        String email = getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
    }

    private String getCurrentUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private void verifyOwnershipOrAdmin(Event event) {
        User currentUser = getCurrentUser();
        if (!currentUser.getRole().name().equals("ADMIN") && 
            !event.getOrganizer().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You do not have permission to modify this event.");
        }
    }

    public EventResponse mapToResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .date(event.getDate())
                .time(event.getTime())
                .location(event.getLocation())
                .capacity(event.getCapacity())
                .registeredCount(event.getRegisteredCount())
                .availableSeats(event.availableSeats())
                .status(event.getStatus())
                .organizerId(event.getOrganizer().getId())
                .organizerName(event.getOrganizer().getName())
                .createdAt(event.getCreatedAt())
                .updatedAt(event.getUpdatedAt())
                .build();
    }
}
