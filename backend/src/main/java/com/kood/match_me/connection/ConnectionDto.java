package com.kood.match_me.connection;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class ConnectionDto {
    private UUID connectId;
    private UUID requesterId;
    private UUID receiverId;
    private ConnectionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    public static ConnectionDto fromConnection(Connection connection) {
        return new ConnectionDto(
                connection.getConnectId(),
                connection.getRequester().getId(),
                connection.getReceiver().getId(),
                connection.getStatus(),
                connection.getCreatedAt(),
                connection.getUpdatedAt()
        );
    }

}
