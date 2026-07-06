package com.notificationsystem.controller;

import com.notificationsystem.dto.request.NotificationRequest;
import com.notificationsystem.dto.response.NotificationResponse;
import com.notificationsystem.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Unified notification endpoint.
     * Accepts a notification payload and routes it to appropriate channels
     * based on user preferences.
     */
    @PostMapping("/notifications")
    public ResponseEntity<NotificationResponse> sendNotification(
            @Valid @RequestBody NotificationRequest request) {
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.ok(response);
    }
}
