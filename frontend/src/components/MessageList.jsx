import React, {useEffect, useLayoutEffect, useRef, useState} from 'react';
import { useChat } from '../context/ChatContext.js';
import { useAuth } from '../context/authContext';
import Message from './Message';
import '../css/MessageList.css';

const MessageList = ({ messages, currentUserId, partner, loadMoreMessages }) => {
    const messagesEndRef = useRef(null);
    const messageListRef = useRef(null);
    const { hasMoreMessages, loading, setError, activeChat } = useChat();
    const { isAuthenticated } = useAuth();
    const [previousMessageCount, setPreviousMessageCount] = useState(0);
    const [isLoadingMore, setIsLoadingMore] = useState(false);
    const [savedScrollHeight, setSavedScrollHeight] = useState(0);

    // Scroll to bottom when new messages arrive
    useEffect(() => {
        if (isLoadingMore && messageListRef.current) {
            const newScrollHeight = messageListRef.current.scrollHeight;
            const scrollDiff = newScrollHeight - savedScrollHeight;
            messageListRef.current.scrollTop += scrollDiff;
            setIsLoadingMore(false);
        }
    }, [messages, isLoadingMore, savedScrollHeight]);

    useEffect(() => {
        const currentMessageCount = messages.length;

        if (!isLoadingMore && currentMessageCount > 0) {
            if (previousMessageCount === 0) {
                setTimeout(() => {
                    scrollToBottom()
                }, 100)

            } else if (currentMessageCount > previousMessageCount) {
                const wasAtBottom = isNearBottom();
                if (wasAtBottom || currentMessageCount <= 5) {
                    setTimeout(() => {
                        scrollToBottom();
                    }, 50);
                }
            }
        }

        setPreviousMessageCount(currentMessageCount);
    }, [messages, isLoadingMore, previousMessageCount]);

    useLayoutEffect(() => {
        if (messages.length > 0 && previousMessageCount === 0) {
            requestAnimationFrame(() => {
                scrollToBottom();
            });
        }
    }, [messages.length, previousMessageCount]);

    // Verify authentication for message loading
    useEffect(() => {
        if (!isAuthenticated && loadMoreMessages) {
            setError('Authentication required to load messages');
        }
    }, [isAuthenticated, loadMoreMessages, setError]);

    const isNearBottom = () => {
        if (!messageListRef.current) return true;

        const { scrollTop, scrollHeight, clientHeight } = messageListRef.current;
        return scrollHeight - scrollTop - clientHeight  < 100;
    }

    const scrollToBottom = () => {
        if (messagesEndRef.current) {
            messagesEndRef.current?.scrollIntoView({behavior: 'smooth'});
        }
    };

    // Load more messages when scrolling to top
    const handleScroll = () => {
        if (!messageListRef.current) return;

        const { scrollTop } = messageListRef.current;

        // If scrolled near top and we have more messages to load
        if (scrollTop < 100 && hasMoreMessages && !loading && loadMoreMessages && isAuthenticated && !isLoadingMore) {
            setSavedScrollHeight(messageListRef.current.scrollHeight);
            setIsLoadingMore(true);
            loadMoreMessages();
        }
    };

    useEffect(() => {
        setPreviousMessageCount(0);
        setIsLoadingMore(false);
        setSavedScrollHeight(0);
    }, [activeChat])

    // Safety check for required props
    if (!partner) {
        return (
            <div className="message-list error">
                <p>Unable to load conversation participant data</p>
            </div>
        );
    }

    // Handle authentication state
    if (!isAuthenticated) {
        return (
            <div className="message-list auth-required">
                <div className="auth-message">
                    <div className="lock-icon">🔒</div>
                    <p>Sign in to view message history</p>
                </div>
            </div>
        );
    }

    return (
        <div
            className="message-list"
            ref={messageListRef}
            onScroll={handleScroll}
        >
            {loading && hasMoreMessages && (
                <div className="loading-more">
                    <span className="loading-indicator">⏳</span>
                    <span>Loading earlier messages...</span>
                </div>
            )}

            {messages.length === 0 ? (
                <div className="no-messages-yet">
                    <div className="empty-chat-icon">💬</div>
                    <p>No messages yet</p>
                    <p>Send a message to start the conversation with {partner?.firstName || 'your contact'}</p>
                </div>
            ) : (
                messages.map((message, index) => (
                    <Message
                        key={message.id}
                        message={message}
                        isOwn={message.senderId === currentUserId}
                        showAvatar={
                            index === 0 ||
                            messages[index - 1].senderId !== message.senderId
                        }
                        partner={partner}
                    />
                ))
            )}

            <div ref={messagesEndRef} />
        </div>
    );
};

export default MessageList;