// src/api/chatService.js
import api from './api';

export const chatApi = {
    // Get all accepted chats (for chat list sidebar)
    getChats: () => {
        return api.get('/chats');
    },

    // Get chats with pagination
    getUserChats: (page = 0, size = 10) => {
        return api.get(`/chats?page=${page}&size=${size}`);
    },

    // Get a specific chat by ID
    getChatById: (chatId) => {
        return api.get(`/chats/${chatId}`);
    },

    // Check if a chat exists between two users
    checkChatExists: (user1Id, user2Id) => {
        return api.get(`/chats/exists?user1Id=${user1Id}&user2Id=${user2Id}`);
    },

    // Create a new chat for a connection
    createChat: (connectionId) => {
        return api.post('/chats', { connectionId });
    },

    // Get messages for a chat with pagination
    getChatMessages: (chatId, page = 0, size = 20) => {
        return api.get(`/chats/${chatId}/messages?page=${page}&size=${size}`);
    },

    // Mark all messages in a chat as read
    markAllMessagesAsRead: (chatId) => {
        return api.put(`/chats/${chatId}/read`);
    },

    // Get unread message count
    getUnreadMessageCount: () => {
        return api.get('/chats/unread_count');
    },
};