import React, { useContext, useEffect, useState } from 'react';
import { ChatContext } from '../context/ChatContext';
import { useAuth } from '../context/authContext';
import '../css/Chatlist.css';
import { useNavigate } from 'react-router-dom';
import {chatApi} from "../api/chatService.js";
import AuthenticatedImage from "./AuthenticatedImage.jsx";

const ChatList = () => {
    const navigate = useNavigate();
    const { chatList, activeChat, selectChat, loading: contextLoading, error: contextError, setError } = useContext(ChatContext);
    const { currentUser, isAuthenticated, loading: authLoading } = useAuth();
    const [isLoading, setIsLoading] = useState(false);
    const [localError, setLocalError] = useState(false);
    const [localChatList, setLocalChatList] = useState([])
    const [hasFetchedChats, setHasFetchedChats] = useState(false);


    // Verify user authentication before loading chats
    useEffect(() => {
        console.log("ChatList mounted")

        if (!isAuthenticated || !currentUser?.id || hasFetchedChats) return;

        const fetchChats = async () => {
            setIsLoading(true)

            try {
                // Verify user has access to chats if needed
                const response = await chatApi.getChats();
                setLocalChatList(response.data || []);
                
            } catch (err) {
                setError(err.message || 'Failed to fetch chats')
                
            } finally {
                setIsLoading(false)
                setHasFetchedChats(true)
            }
        }
        fetchChats()
    }, [isAuthenticated, currentUser?.id]);

    const handleChatSelect = (chatId) => {
        if (!isAuthenticated) {
            setError('Please sign in to access chats');
            return;
        }

        if (activeChat?.id !== chatId) {
            selectChat(chatId);
        }

        navigate(`/chats/${chatId}`)
    };

    const formatTime = (timestamp) => {
        if (!timestamp) return '';

        const date = new Date(timestamp);
        const now = new Date();

        // If message is from today, show time
        if (date.toDateString() === now.toDateString()) {
            return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        }

        // If message is from this week, show day name
        const daysAgo = Math.floor((now - date) / (1000 * 60 * 60 * 24));
        if (daysAgo < 7) {
            return date.toLocaleDateString([], { weekday: 'short' });
        }

        // Otherwise show date
        return date.toLocaleDateString([], { month: 'short', day: 'numeric' });
    };

    // Handle authentication loading state
    if (authLoading) {
        return (
            <div className="chat-list-loading">
                <p>Authenticating...</p>
            </div>
        );
    }

    // Handle authentication requirement
    if (!isAuthenticated) {
        return (
            <div className="chat-list-error">
                <p>Please sign in to view your conversations</p>
            </div>
        );
    }

    // Handle chat loading state
    if ((contextLoading || isLoading) && hasFetchedChats) {
        return (
            <div className="chat-list-loading">
                <p>Loading conversations...</p>
            </div>
        );
    }

    // Handle error state
    if (localError || contextError) {
        return (
            <div className="chat-list-error">
                <p>{localError || contextError}</p>
                <small>Please try again later or contact support</small>
            </div>
        );
    }

    const displayChats = chatList.length > 0 ? chatList : localChatList;

    // Handle empty chat list
    if (displayChats.length === 0) {
        return (
            <div className="chat-list-empty">
                <p>No conversations yet</p>
                <small>Connect with people to start chatting</small>
            </div>
        );
    }

    return (
        <div className="chat-list">
            {displayChats.map(chat => {
                // Find the other participant in the chat (not the current user)
                const partner = chat.partner || chat.participants?.find(
                    participant => participant.id !== currentUser?.id
                );

                // Get the last message preview
                const lastMessage = chat.lastMessage?.content || '';

                // Truncate long messages
                const messagePreview = lastMessage.length > 30
                    ? lastMessage.substring(0, 30) + '...'
                    : lastMessage;

                return (
                    <div
                        key={chat.id}
                        className={`chat-item ${activeChat?.id === chat.id ? 'active' : ''} ${chat.unreadCount > 0 ? 'unread' : ''}`}
                        onClick={() => handleChatSelect(chat.id)}
                    >
                        <div className="avatar">
                            <div className="chat-avatar">
                                {partner?.profilePictureUrl ? (
                                    <AuthenticatedImage
                                        src={partner.profilePictureUrl}
                                        alt="Chat"
                                        className="avatar"
                                    />
                                ) : (
                                    <div className="default-avatar">
                                        {(partner?.firstName || 'User').charAt(0).toUpperCase()}
                                    </div>
                                )}
                            </div>
                            <span className={`online-indicator ${chat.online ? "online" : ""}`} ></span>
                        </div>

                        <div className="chat-info">
                            <div className="chat-header">
                                <h4>{partner?.firstName ? `${partner.firstName} ${partner?.lastName}` : "Chat Partner"}</h4>
                                <span className="timestamp">{formatTime(chat.updatedAt || chat.createdAt)}</span>
                            </div>
                            <div className="chat-preview">
                                <p>{messagePreview || 'Start a conversation'}</p>
                                {chat.unreadCount > 0 && (
                                    <span className="unread-count">{chat.unreadCount}</span>
                                )}
                            </div>
                        </div>
                    </div>
                );
            })}
        </div>
    );
};

export default ChatList;