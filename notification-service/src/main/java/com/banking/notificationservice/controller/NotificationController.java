
package com.banking.notificationservice.controller;

import com.banking.notificationservice.client.AccountClient;
import com.banking.notificationservice.entity.Notification;
import com.banking.notificationservice.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final AccountClient accountClient;

    // Get logged-in user's notifications
    @GetMapping("/me")
    public ResponseEntity<List<Notification>> getMyNotifications(
            @RequestHeader("X-Authenticated-User") String email) {

        String accountNumber =
                accountClient.getAccountNumber(email);

        return ResponseEntity.ok(
                notificationRepository
                        .findByAccountNumberOrderByCreatedAtDesc(accountNumber)
        );
    }

    // Get unread notification count
    @GetMapping("/me/unread-count")
    public ResponseEntity<Long> getUnreadCount(
            @RequestHeader("X-Authenticated-User") String email) {

        String accountNumber =
                accountClient.getAccountNumber(email);

        return ResponseEntity.ok(
                notificationRepository
                        .countByAccountNumberAndIsReadFalse(accountNumber)
        );
    }

    // Mark one notification as read
    @PatchMapping("/me/{notificationId}/read")
    public ResponseEntity<Notification> markAsRead(
            @RequestHeader("X-Authenticated-User") String email,
            @PathVariable String notificationId) {

        String accountNumber =
                accountClient.getAccountNumber(email);

        Notification notification = notificationRepository
                .findById(notificationId)
                .filter(n -> n.getAccountNumber().equals(accountNumber))
                .orElse(null);

        if (notification == null) {
            return ResponseEntity.notFound().build();
        }

        notification.setRead(true);

        return ResponseEntity.ok(
                notificationRepository.save(notification)
        );
    }

    // Mark all notifications as read
    @PatchMapping("/me/read-all")
    public ResponseEntity<Void> markAllAsRead(
            @RequestHeader("X-Authenticated-User") String email) {

        String accountNumber =
                accountClient.getAccountNumber(email);

        List<Notification> notifications =
                notificationRepository
                        .findByAccountNumberOrderByCreatedAtDesc(accountNumber);

        notifications.forEach(notification -> notification.setRead(true));

        notificationRepository.saveAll(notifications);

        return ResponseEntity.noContent().build();
    }
}
