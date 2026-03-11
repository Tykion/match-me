import React, { useState } from 'react';
import { useAuth } from '../context/authContext';
import '../css/Message.css';
import AuthenticatedImage from "./AuthenticatedImage.jsx";

const Message = ({ message, isOwn, showAvatar, partner }) => {
    const [showOptions, setShowOptions] = useState(false);

    const formatTime = (dateString) => {
        if (!dateString) return '';

        const date = new Date(dateString);
        return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    };

    // Safety check for required props
    if (!message || !partner) {
        return null;
    }

    return (
        <div className={`message-container ${isOwn ? 'own' : ''}`}>
            {showAvatar && !isOwn && (
                <div className="message-avatar">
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
            )}

            <div className={`message ${isOwn ? 'own' : ''}`}>
                <div
                    className="message-content"
                    onMouseEnter={() => setShowOptions(true)}
                    onMouseLeave={() => setShowOptions(false)}
                >
                    <p>{message.content}</p>
                </div>

                <div className="message-info">
                    <span className="message-time">{formatTime(message.createdAt)}</span>

                    {isOwn && (
                        <span className="message-status">
                            {message.read ? (
                                <span className="read-status" title="Read">✓✓</span>
                            ) : (
                                <span className="sent-status" title="Sent">✓</span>
                            )}
                        </span>
                    )}
                </div>
            </div>
        </div>
    );
};

export default Message;