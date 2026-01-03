package com.example.orderplatform.controller;

import com.example.orderplatform.domain.NotificationLog;
import com.example.orderplatform.dto.notification.NotificationResponse;
import com.example.orderplatform.repository.NotificationLogRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/notifications")
public class AdminNotificationController {

    private final NotificationLogRepository notificationRepo;

    public AdminNotificationController(NotificationLogRepository notificationRepo) {
        this.notificationRepo = notificationRepo;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<NotificationResponse> list(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        Page<NotificationLog> logs = notificationRepo.findAll(PageRequest.of(page, size));
        return logs.map(n -> {
            NotificationResponse resp = new NotificationResponse();
            resp.setId(n.getId());
            resp.setEventType(n.getEventType());
            resp.setOrderId(n.getOrderId());
            resp.setPayload(n.getPayload());
            resp.setCreatedAt(n.getCreatedAt());
            resp.setStatus(n.getStatus());
            return resp;
        });
    }
}
