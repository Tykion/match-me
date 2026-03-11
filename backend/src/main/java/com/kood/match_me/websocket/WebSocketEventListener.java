package com.kood.match_me.websocket;

import com.kood.match_me.chat.ChatService;
import com.kood.match_me.notification.NotificationService;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final UserService userService;
    private final ChatService chatService;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = headerAccessor.getUser().getName();

        UserEntity user = userService.findByEmail(username);
        userService.setUserOnline(user, true);
        chatService.sendOnlineStatusUpdateToContacts(user, true);
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = headerAccessor.getUser().getName();

        UserEntity user = userService.findByEmail(username);
        userService.setUserOnline(user, false);
        chatService.sendOnlineStatusUpdateToContacts(user, false);
    }
}
