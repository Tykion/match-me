package com.kood.match_me.notification;

import lombok.Builder;
import lombok.Value;
import java.time.Instant;

@Value
@Builder
public class NotificationMessage {
    NotificationType type;
    Object data;

    @Builder.Default
    Instant timestamp = Instant.now();
}
