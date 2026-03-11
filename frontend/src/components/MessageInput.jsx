import React, { useState, useEffect, useRef } from 'react';
import { useChat } from '../context/ChatContext.js';
import { useAuth } from '../context/authContext';
import '../css/MessageInput.css';

const MessageInput = ({ partnerName, isAuthenticated }) => {
    const [message, setMessage] = useState('');
    const { sendMessage, updateTypingStatus, setError, loading } = useChat();
    const { currentUser } = useAuth();
    const textareaRef = useRef(null);
    const typingTimeoutRef = useRef(null);
    const [isSending, setIsSending] = useState(false);

    useEffect(() => {
        return () => {
            // Clean up typing status when component unmounts
            if (typingTimeoutRef.current) {
                clearTimeout(typingTimeoutRef.current);
            }
            updateTypingStatus(false);
        };
    }, []);

    const handleKeyDown = (e) => {
        // Send message on Enter (not with Shift)
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            handleSendMessage();
        }
    };

    const handleChange = (e) => {
        setMessage(e.target.value);

        // Only update typing status if authenticated
        if (!isAuthenticated || !currentUser) {
            return;
        }

        // Update typing status
        updateTypingStatus(true);

        // Clear previous timeout
        if (typingTimeoutRef.current) {
            clearTimeout(typingTimeoutRef.current);
        }

        // Set new timeout to stop typing indicator after 2 seconds
        typingTimeoutRef.current = setTimeout(() => {
            updateTypingStatus(false);
        }, 3000);
    };

    const handleSendMessage = async () => {
        // Authentication check
        if (!isAuthenticated) {
            setError('You must be signed in to send messages');
            return;
        }

        if (!currentUser) {
            setError('User data unavailable');
            return;
        }

        if (message.trim() && !isSending) {
            setIsSending(true);

            const messageToSend = message.trim();
            setMessage("");
            try {
                await sendMessage(messageToSend);

                // Clear typing status
                if (typingTimeoutRef.current) {
                    clearTimeout(typingTimeoutRef.current);
                }
                updateTypingStatus(false);

            } catch (err) {
                setMessage(messageToSend);
                setError(err.message || 'Failed to send message');
            } finally {
                setIsSending(false);

                setTimeout(() => {
                    if (textareaRef.current && !textareaRef.current.disabled) {
                        textareaRef.current.focus();
                    }
                }, 0);
            }
        }
    };

    // Auto-resize textarea
    useEffect(() => {
        if (textareaRef.current) {
            textareaRef.current.style.height = 'auto';
            textareaRef.current.style.height = `${textareaRef.current.scrollHeight}px`;
        }
    }, [message]);

    const isInputDisabled = !isAuthenticated || isSending;

    return (
        <div className="message-input-container">
            <textarea
                ref={textareaRef}
                className="message-input"
                placeholder={isAuthenticated ? `Message ${partnerName}` : 'Sign in to send messages'}
                value={message}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
                rows={1}
                disabled={isInputDisabled}
            />
            <button
                className="send-button"
                onClick={handleSendMessage}
                disabled={!message.trim() || !isAuthenticated || isSending}
            >
                <span className="send-icon">{isSending ? '⏳' : '📤'}</span>
            </button>

            {!isAuthenticated && (
                <div className="auth-warning">
                    <p>Please sign in to send messages</p>
                </div>
            )}
        </div>
    );
};

export default MessageInput;