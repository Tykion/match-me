import React, { useEffect, useContext } from 'react';
import { useAuth } from '../context/authContext';
import { ChatContext } from '../context/ChatContext';
import MessageList from './MessageList';
import MessageInput from './MessageInput';
import '../css/ChatWindow.css';
import AuthenticatedImage from "./AuthenticatedImage.jsx";

const ChatWindow = ({ isActive = false }) => {
    const {
        activeChat,
        messages,
        isPartnerTyping,
        loading,
        error,
        loadMoreMessages,
        hasMoreMessages,
        setError
    } = useContext(ChatContext);

    const { currentUser, isAuthenticated, loading: authLoading } = useAuth();

    // Verify authentication and chat access
    useEffect(() => {
        if (!isActive) return;

        if (!isAuthenticated && !authLoading) {
            setError('Please sign in to view this conversation');
        }

        if (isAuthenticated && activeChat && currentUser) {
            // Verify user is a participant in this chat
            //console.log('Participants:', activeChat.participants);
            

            
        }
    }, [isAuthenticated, activeChat, currentUser, authLoading, isActive, setError]);

    // Early return if component is not active
    if (!isActive) {
        return null;
    }

    // Handle authentication loading
    if (authLoading) {
        return (
            <div className="chat-window-loading">
                <div className="loading-state">
                    <p>Authenticating...</p>
                </div>
            </div>
        );
    }

    // Handle unauthenticated users
    if (!isAuthenticated) {
        return (
            <div className="chat-window-error">
                <div className="error-state">
                    <div className="error-icon">🔒</div>
                    <h3>Authentication Required</h3>
                    <p>Please sign in to view and send messages</p>
                </div>
            </div>
        );
    }

    // Handle no active chat
    if (!activeChat) {
        return (
            <div className="chat-window-empty">
                <div className="empty-state">
                    <div className="empty-icon">💬</div>
                    <h3>Select a conversation</h3>
                    <p>Choose a chat from the list or start a new conversation</p>
                </div>
            </div>
        );
    }

    // Handle loading state
    if (loading && messages.length === 0) {
        return (
            <div className="chat-window-loading">
                <div className="loading-state">
                    <p>Loading messages...</p>
                </div>
            </div>
        );
    }

    // Handle error state
    if (error) {
        return (
            <div className="chat-window-error">
                <div className="error-state">
                    <div className="error-icon">⚠️</div>
                    <h3>Something went wrong</h3>
                    <p>{error}</p>
                </div>
            </div>
        );
    }

    // Find the partner info from activeChat
    const partner = activeChat.partner 

    // Ensure we have valid user data
    if (!currentUser || !partner) {
        return (
            <div className="chat-window-error">
                <div className="error-state">
                    <div className="error-icon">⚠️</div>
                    <h3>User data unavailable</h3>
                    <p>Unable to load chat participants</p>
                </div>
            </div>
        );
    }
    return (
        <div className="chat-window">
            <div className="chat-header">
                <div className="chat-partner">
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
                    <div className="partner-info">
                        <h3>{partner?.firstName ? `${partner.firstName} ${partner?.lastName}` : "Chat Partner"}</h3>
                    </div>
                </div>
            </div>

            <MessageList
                messages={messages}
                currentUserId={currentUser.userId}
                partner={partner}
                loadMoreMessages={hasMoreMessages ? loadMoreMessages : null}
            />

            {isPartnerTyping && (
                <span className="typing-indicator">typing...</span>
            )}

            <MessageInput
                partnerName={partner?.firstName || 'Chat Partner'}
                isAuthenticated={isAuthenticated}
            />
        </div>
    );
};

export default ChatWindow;