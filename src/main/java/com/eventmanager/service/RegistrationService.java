package com.eventmanager.service;

import com.eventmanager.dto.response.RegistrationResponse;
import com.eventmanager.entity.Event;
import com.eventmanager.entity.Registration;
import com.eventmanager.entity.User;
import com.eventmanager.enums.EventStatus;
import com.eventmanager.enums.RegistrationStatus;
import com.eventmanager.exception.BadRequestException;
import com.eventmanager.exception.EventFullException;
import com.eventmanager.exception.ResourceNotFoundException;
import com.eventmanager.exception.UnauthorizedException;
import com.eventmanager.repository.EventRepository;
import com.eventmanager.repository.RegistrationRepository;
import com.eventmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public RegistrationResponse registerForEvent(Long eventId) {
        User user = getCurrentUser();
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.getStatus() != EventStatus.APPROVED) {
            throw new BadRequestException("You can only register for approved events");
        }

        if (registrationRepository.existsByUserIdAndEventIdAndStatus(user.getId(), eventId, RegistrationStatus.CONFIRMED)) {
            throw new BadRequestException("You are already registered for this event");
        }

        if (event.isFull()) {
            throw new EventFullException("Event is at full capacity");
        }

        // Increment count and save event
        event.setRegisteredCount(event.getRegisteredCount() + 1);
        eventRepository.save(event);

        // Create registration
        Registration registration = Registration.builder()
                .user(user)
                .event(event)
                .status(RegistrationStatus.CONFIRMED)
                .build();

        return mapToResponse(registrationRepository.save(registration));
    }

    @Transactional
    public void cancelRegistration(Long eventId) {
        User user = getCurrentUser();
        Registration registration = registrationRepository.findByUserIdAndEventId(user.getId(), eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));

        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new BadRequestException("Registration is already cancelled");
        }

        registration.setStatus(RegistrationStatus.CANCELLED);
        registration.setCancelledAt(LocalDateTime.now());
        registrationRepository.save(registration);

        Event event = registration.getEvent();
        event.setRegisteredCount(event.getRegisteredCount() - 1);
        eventRepository.save(event);
    }

    public List<RegistrationResponse> getMyRegistrations() {
        User user = getCurrentUser();
        return registrationRepository.findByUserIdOrderByRegisteredAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<RegistrationResponse> getEventRegistrations(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
                
        User currentUser = getCurrentUser();
        if (!currentUser.getRole().name().equals("ADMIN") && 
            !event.getOrganizer().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You do not have permission to view these registrations.");
        }
        
        return registrationRepository.findByEventIdOrderByRegisteredAtAsc(eventId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
    }

    private RegistrationResponse mapToResponse(Registration registration) {
        return RegistrationResponse.builder()
                .id(registration.getId())
                .userId(registration.getUser().getId())
                .userName(registration.getUser().getName())
                .userEmail(registration.getUser().getEmail())
                .eventId(registration.getEvent().getId())
                .eventTitle(registration.getEvent().getTitle())
                .status(registration.getStatus())
                .registeredAt(registration.getRegisteredAt())
                .cancelledAt(registration.getCancelledAt())
                .build();
    }
}
