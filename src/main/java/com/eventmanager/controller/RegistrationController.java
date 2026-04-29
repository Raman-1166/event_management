package com.eventmanager.controller;

import com.eventmanager.dto.response.ApiResponse;
import com.eventmanager.dto.response.RegistrationResponse;
import com.eventmanager.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @PostMapping("/events/{eventId}/register")
    public ResponseEntity<RegistrationResponse> register(@PathVariable Long eventId) {
        return ResponseEntity.ok(registrationService.registerForEvent(eventId));
    }

    @DeleteMapping("/events/{eventId}/cancel")
    public ResponseEntity<ApiResponse> cancelRegistration(@PathVariable Long eventId) {
        registrationService.cancelRegistration(eventId);
        return ResponseEntity.ok(ApiResponse.ok("Registration cancelled successfully"));
    }

    @GetMapping("/my")
    public ResponseEntity<List<RegistrationResponse>> getMyRegistrations() {
        return ResponseEntity.ok(registrationService.getMyRegistrations());
    }

    @GetMapping("/events/{eventId}")
    public ResponseEntity<List<RegistrationResponse>> getEventRegistrations(@PathVariable Long eventId) {
        return ResponseEntity.ok(registrationService.getEventRegistrations(eventId));
    }
}
