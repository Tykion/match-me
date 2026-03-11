package com.kood.match_me.chat;

import com.kood.match_me.chat.entity.ChatEntity;
import com.kood.match_me.chat.repository.ChatRepository;
import com.kood.match_me.connection.Connection;
import com.kood.match_me.connection.ConnectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ChatInitializerService {

    @Autowired
    private ConnectionRepository connectionRepository;

    @Autowired
    private ChatRepository chatRepository;

    /**
     * Scheduled task to create chats for accepted connections without existing chats.
     * Runs every 60 seconds.
     */
    @Scheduled(fixedRate = 60000) // every 60 seconds
    public void createChatsForAcceptedConnections() {
        var connectionsWithoutChats = connectionRepository.findAcceptedConnectionsWithoutChat();

        for (Connection connection : connectionsWithoutChats) {
            ChatEntity chat = new ChatEntity();
            chat.setConnection(connection);
            chatRepository.save(chat);
        }
    }
}
