import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/authContext.jsx';
import { ChatContext } from '../context/ChatContext';
import ChatList from '../components/ChatList.jsx';
import ChatWindow from '../components/ChatWindow.jsx';
import '../css/ChatPage.css';

const ChatPage = () => {
    const { currentUser, isAuthenticated, loading: authLoading } = useAuth();
    const navigate = useNavigate();
    const [isChatActive, setIsChatActive] = useState(false);

    // Get chat context methods using the updated properties from ChatProvider
    const {
        chatList,
        activeChat,
        deSelectChat,
        loading: chatLoading,
        error,
        setError,
        selectChat,
        refreshChatList,
        unreadCount,
    } = useContext(ChatContext);

    useEffect(() => {
        refreshChatList();
    }, []);

    useEffect(() => {
        if (activeChat) {
            setIsChatActive(true);
        } else {
            setIsChatActive(false);
        }
    }, [activeChat]);

    // Redirect to login if not authenticated
    useEffect(() => {
        // Don't redirect while still checking auth
        if (authLoading) return;

        if (!isAuthenticated) {
            navigate('/login', {
                replace: true,
                state: { from: '/chats', message: 'Please sign in to access your messages' }
            });
        }
    }, [isAuthenticated, authLoading, navigate]);

    const handleGoBack = () => {
        deSelectChat();
    }

    // Early return during auth loading
    if (authLoading) {
        return (
            <div className="chat-page-loading">
                <div className="loading-spinner"></div>
                <p>Authenticating...</p>
            </div>
        );
    }

    // Early return if not authenticated (while redirect happens)
    if (!isAuthenticated) {
        return (
            <div className="chat-page-unauthorized">
                <div className="unauthorized-icon">🔒</div>
                <h2>Authentication Required</h2>
                <p>Please sign in to access your messages</p>
                <button
                    className="login-button"
                    onClick={() => navigate('/login')}
                >
                    Go to Login
                </button>
            </div>
        );
    }

    return (
        <div className="chat-page">
            <button className={`chat-back ${!isChatActive ? "chat-active" : ""}`}
                    onClick={() => {handleGoBack()}}
            >⬅</button>
                <div className={`chat-sidebar ${isChatActive ? "chat-active" : ""}`}>
                    <div className="chat-sidebar-header">
                        <h2>Messages {unreadCount > 0 && <span className="unread-badge">{unreadCount}</span>}</h2>
                        {isAuthenticated && currentUser && (
                            <div className="user-status">
                                <span className="status-indicator online"></span>
                                <span className="username">{currentUser?.firstName}</span>
                            </div>
                        )}
                    </div>

                    {error && (
                        <div className="chat-error-message">
                            <p>{error}</p>
                            <button onClick={() => setError(null)}>Dismiss</button>
                        </div>
                    )}

                    <ChatList />
                </div>

            <div className="chat-main">

                {/* Only render ChatWindow when chat is active */}
                {isChatActive ? (
                    <ChatWindow isActive={true} />
                ) : (
                    <div className="chat-placeholder">
                        <div className="empty-state">
                            <div className="empty-icon">💬</div>
                            <h3>Start Chatting</h3>
                            {chatList.length > 0 ? (
                                <p>Click the "Open Chat" button or select a conversation from the list</p>
                            ) : (
                                <p>Connect with people to start messaging</p>
                            )}
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
};

export default ChatPage;