// src/context/ChatProvider.jsx
import React, {useState, useEffect, useRef} from 'react';
import {ChatContext} from './ChatContext';
import {chatApi} from '../api/chatService.js';
import {websocketService} from '../api/chatWebSocket.js';
import {userApi} from '../api/user.js';
import {useAuth} from './authContext.jsx';
import {useNotification} from "./notificationContext.jsx";

export const ChatProvider = ({children}) => {
    const {currentUser} = useAuth();
    const { onlineStatusUpdate, newChatMessage, setHasChatNotification } = useNotification();
    const [chatList, setChatList] = useState([]);
    const [activeChat, setActiveChat] = useState(null);
    const [messages, setMessages] = useState([]);
    const [unreadCount, setUnreadCount] = useState(0);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [isPartnerTyping, setIsPartnerTyping] = useState(false);
    const [initialLoadDone, setInitialLoadDone] = useState(false);
    const [currentPage, setCurrentPage] = useState(0);
    const [hasMoreMessages, setHasMoreMessages] = useState(true);
    const activeChatRef = useRef(null);

    useEffect(() => {
        if (!currentUser) return;
        incrementUnreadCount()
        updateChatList(newChatMessage);
    },[newChatMessage]);

    useEffect(() => {
        if (!currentUser) return;
        handleOnlineStatusUpdate(onlineStatusUpdate);
    },[onlineStatusUpdate])

    const handleOnlineStatusUpdate = (update) => {
        if (!update) return;

        setChatList(prev => {
            return prev.map(chat => {
                if (chat.partner.userId === update.userId) {
                    return {
                        ...chat,
                        online: update.online
                    };
                }
                return chat;
            });
        });
    }

    // so websockets wont subscribe twice due to strict mode double render
    const connectionInitialized = useRef(false);

    useEffect(() => {
        activeChatRef.current = activeChat;
        if (unreadCount > 0) {
            setHasChatNotification(true);
        } else {
            setHasChatNotification(false);
        }
    }, [activeChat, unreadCount]);

    useEffect(  () => {
        if (!currentUser) return;
        if (connectionInitialized.current === true) return;
        if (currentUser) {
            initializeChat();
        }
        connectionInitialized.current = true;
        return () => {
            if (currentUser) {
                cleanupWebSocketSubscriptions();
            }
        };
    }, [currentUser?.userId]);

    const initializeChat = async () => {
        try {
            await fetchChatList();
            await fetchUnreadCount();
        } catch (error) {
            console.error("Error initializing chat", error);
            setError("Failed to initialize chat service");
        }
    }

    useEffect(() => {
        const handleStorageChange = (e) => {
            if (e.key === 'token') {
                websocketService.forceReconnect().catch(err => {
                    console.error('Error reconnecting after token change:', err);
                });
            }
        };

        window.addEventListener('storage', handleStorageChange);

        const connectionCheckInterval = setInterval(() => {
            if (currentUser && !websocketService.isConnected()) {
                console.log('Connection check: reconnecting websocket');
                websocketService.forceReconnect().catch(err => {
                    console.error('Error during automatic reconnection:', err);
                });
            }
        }, 30000);

        return () => {
            window.removeEventListener('storage', handleStorageChange);
            clearInterval(connectionCheckInterval);
        };
    }, [currentUser]);

    const cleanupWebSocketSubscriptions = async () => {
        try {
            if (activeChat) {
                await websocketService.unsubscribe(`/topic/chats/${activeChat.id}`);
                await websocketService.unsubscribe(`/topic/chats/${activeChat.id}/typing`);
                await websocketService.unsubscribe(`/topic/chats/${activeChat.id}/read`);
            }

            if (currentUser) {
                await websocketService.unsubscribe(`/user/queue/notifications`);
                await websocketService.unsubscribe(`/queue/errors/${currentUser.userId}`);
            }
        } catch (error) {
            console.error('Error cleaning up WebSocket subscriptions:', error);
        }
    };

    const handleConnectionIssue = async () => {
        setError('Connection lost. Attempting to reconnect...');
        try {
            await websocketService.forceReconnect();
            if (activeChat) {
                await selectChat(activeChat.id);
            }
            setError(null);
        } catch (err) {
            console.error('Failed to reconnect:', err);
            setError('Connection lost. Please refresh the page.');
        }
    };

    const sortChatList = (chats) => {
        return chats.sort((a, b) => new Date(b.updatedAt) - new Date(a.updatedAt));
    }

    const updateChatList = (message) => {
        setChatList(prev => {
            const chatIndex = prev.findIndex(chat => chat.id === message.chatId);

            if (chatIndex === -1) {
                fetchChatList();
                return prev;
            }

            const updatedChat = {
                ...prev[chatIndex],
                updatedAt: message.createdAt,
                lastMessage: message,
                unreadCount: message.chatId === activeChatRef.current?.id ? 0 : prev[chatIndex].unreadCount + 1
            };

            if (chatIndex === 0) {
                return [updatedChat, ...prev.slice(1)]
            }

            const newChats = [...prev];
            newChats.splice(chatIndex, 1);
            return [updatedChat, ...newChats];
        });
    }

    const fetchChatList = async () => {
        setLoading(true);
        setError(null);

        try {
            const response = await chatApi.getChats();
            setChatList(sortChatList(response.data));
        } catch (err) {
            console.error("Error fetching chat list:", err);
            setError("Failed to load chats");
        } finally {
            setLoading(false);
        }
    };

    const fetchUnreadCount = async () => {
        try {
            const response = await chatApi.getUnreadMessageCount();
            setUnreadCount(response.data.count);
        } catch (err) {
            console.error('Error fetching unread count:', err);
        }
    };

    const handleNewChat = (chat) => {
        setChatList(prev => {
            const exists = prev.some(c => c.id === chat.id);
            return exists ? prev : [chat, ...prev];
        });
    };

    const selectChat = async (chatId) => {
        setLoading(true);
        setError(null);

        try {
            await deSelectChat()

            const chatResponse = await chatApi.getChatById(chatId);
            const selectedChat = chatResponse.data;
            setActiveChat(selectedChat);

            setMessages(selectedChat.recentMessages ? selectedChat.recentMessages.reverse() : []);
            setCurrentPage(0);
            setHasMoreMessages(true);
            setInitialLoadDone(true);

            await websocketService.subscribeToChatMessages(chatId, handleNewMessage);
            await websocketService.subscribeToTypingStatus(chatId, handleTypingStatus);
            await websocketService.subscribeToReadStatus(chatId, handleReadStatus);

            await markMessagesAsRead(chatId);

            setChatList(prev =>
                prev.map(chat => chat.id === chatId ? {...chat, unreadCount: 0} : chat)
            );
        } catch (err) {
            console.error('Error selecting chat:', err);
            setError('Failed to load chat');
        } finally {
            setLoading(false);
        }
    };

    const deSelectChat = async () => {
        setLoading(true);
        setError(null);

        try {
            if (activeChat) {
                await websocketService.unsubscribe(`/topic/chat/${activeChat.id}`);
                await websocketService.unsubscribe(`/topic/chat/${activeChat.id}/typing`);
                await websocketService.unsubscribe(`/topic/chat/${activeChat.id}/read`);
            }

            setActiveChat(null);
        } catch (error) {
            console.error("Error deselecting chat:", error);
        } finally {
            setLoading(false);
        }

    }

    const loadMoreMessages = async () => {
        if (!activeChat || !hasMoreMessages || loading) return;

        setLoading(true);
        const nextPage = currentPage + 1;

        try {
            const response = await chatApi.getChatMessages(activeChat.id, nextPage);
            const data = response.data;

            if (data.messages.length === 0) {
                setHasMoreMessages(false);
            } else {
                setMessages(prev => {
                    const existingIds = new Set(prev.map(msg => msg.id));
                    const newMessages = data.messages.reverse().filter(msg => !existingIds.has(msg.id));
                    return [...newMessages, ...prev];
                });
                setCurrentPage(nextPage);
            }
        } catch (err) {
            console.error('Error loading more messages:', err);
            setError('Failed to load more messages');
        } finally {
            setLoading(false);
        }
    };

    const markMessagesAsRead = async (chatId) => {
        try {
            await chatApi.markAllMessagesAsRead(chatId);
            await fetchUnreadCount();
        } catch (err) {
            console.error('Error marking messages as read:', err);
        }
    };

    const handleNewMessage = (message) => {
        if (!message) return;
        if (activeChatRef.current?.id === message.chatId) {
            setMessages(prev => [...prev, message]);
            if (message.senderId !== currentUser.userId) {
                markMessagesAsRead(activeChatRef.current.id);
            }
        } else {
            incrementUnreadCount()
        }

        updateChatList(message);
    };

    const incrementUnreadCount = () => {
        setUnreadCount(prev => prev + 1);
    };

    const handleTypingStatus = (status) => {
        if (status.userId !== currentUser.userId) {
            setIsPartnerTyping(status.isTyping);

            if (status.isTyping) {
                setTimeout(() => {
                    console.log("timeout")
                    setIsPartnerTyping(false);
                }, 10000);
            }
        }
    };

    const handleReadStatus = (status) => {
        if (activeChat && status.userId !== currentUser.userId) {
            setMessages(prev =>
                prev.map(msg =>
                    msg.senderId === currentUser.userId ? {...msg, read: true} : msg
                )
            );
        }
    };

    const sendMessage = async (content) => {
        if (!activeChat || !content.trim()) return;

        try {
            await websocketService.sendChatMessage(
                activeChat.id,
                currentUser.userId,
                content
            );

        } catch (err) {
            console.error('Error sending message:', err);
            setError('Failed to send message');
        }
    };

    const updateTypingStatus = async (isTyping) => {
        if (!activeChat) return;

        try {
            await websocketService.updateTypingStatus(
                activeChat.id,
                currentUser.userId,
                isTyping
            );
        } catch (err) {
            console.error('Error updating typing status:', err);
        }
    };

    const createChat = async (connectionId) => {
        try {
            const response = await chatApi.createChat(connectionId);
            const newChat = response.data;
            setChatList(prev => [newChat, ...prev]);
            return newChat.id;
        } catch (err) {
            console.error('Error creating chat:', err);
            setError('Failed to create chat');
            throw err;
        }
    };

    const checkChatExists = async (otherUserId) => {
        if (!currentUser) return {exists: false};

        try {
            const response = await chatApi.checkChatExists(currentUser.userId, otherUserId);
            return response.data;
        } catch (err) {
            console.error('Error checking if chat exists:', err);
            setError('Failed to check chat existence');
            return {exists: false};
        }
    };

    // New helper method to get user profile data for a specific chat participant
    const getUserProfile = async (userId) => {
        try {
            const response = await userApi.getUser(userId);
            return response.data;
        } catch (err) {
            console.error(`Error fetching user profile for user ID ${userId}:`, err);
            return null;
        }
    };

    // New method to get current user profile data
    const getCurrentUserProfile = async () => {
        try {
            const response = await userApi.getCurrentUserProfile();
            return response.data;
        } catch (err) {
            console.error('Error fetching current user profile:', err);
            setError('Failed to load user profile');
            throw err;
        }
    };

    // New method to check if user profile is complete
    const checkProfileCompletion = async () => {
        try {
            const response = await userApi.getIsProfileComplete();
            return response.data.isComplete;
        } catch (err) {
            console.error('Error checking profile completion:', err);
            return false;
        }
    };

    const value = {
        chatList,
        activeChat,
        setActiveChat,
        deSelectChat,
        messages,
        unreadCount,
        loading,
        error,
        isPartnerTyping,
        hasMoreMessages,
        selectChat,
        loadMoreMessages,
        sendMessage,
        updateTypingStatus,
        createChat,
        checkChatExists,
        refreshChatList: fetchChatList,
        refreshUnreadCount: fetchUnreadCount,
        handleConnectionIssue,
        getCurrentUserProfile,
        getUserProfile,
        checkProfileCompletion,
        setError
    };

    return (
        <ChatContext.Provider value={value}>
            {children}
        </ChatContext.Provider>
    );
};
