package com.kood.match_me.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final SimpMessagingTemplate messagingTemplate;

    public void sendNotificationToUser(NotificationType type, Object content, String username) {
        NotificationMessage notification = NotificationMessage.builder()
                .type(type)
                .data(content)
                .build();

        try {
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/notifications",
                    notification
            );
        } catch (Exception e) {
            System.err.println("Error sending websocket notification: " + e.getMessage());
        }
    }
}
