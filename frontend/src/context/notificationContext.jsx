import React, {createContext, useContext, useEffect, useRef, useState} from "react";
import {useAuth} from "./authContext.jsx";
import websocketService from "../api/chatWebSocket.js";
import {useLocation} from "react-router-dom";
import {chatApi} from "../api/chatService.js";
import {connectionApi} from "../api/connection.js";

const notificationContext = createContext();
export const useNotification = () => useContext(notificationContext);

export const NotificationProvider = ({ children }) => {
    const {currentUser, checkAuth} = useAuth();
    const [hasChatNotification, setHasChatNotification] = useState(false);
    const [hasConnectionNotification, setHasConnectionNotification] = useState(false);
    const [error, setError] = useState("");
    const location = useLocation();
    const locationRef = useRef(null);
    const [connectionsRefreshTrigger, setConnectionsRefreshTrigger] = useState(0);
    const [chatRefreshTrigger, setChatRefreshTrigger] = useState(0);
    const [onlineStatusUpdate, setOnlineStatusUpdate] = useState(null);
    const [newChatMessage, setNewChatMessage] = useState(null);
    const connectionInitialized = useRef(false);

    useEffect(() => {
        locationRef.current = location;
    }, [location]);

    useEffect(() => {
        if (!currentUser) return;

        async function initialize() {
            await initializeWebsocketConnection()
            await fetchNotifications();
        }
        if (connectionInitialized.current === false) {
            initialize();
            connectionInitialized.current = true;
        }
        return () => {
            websocketService.disconnect();
        }
    }, [currentUser?.userId]);

    const fetchNotifications = async () => {
        try {
            const connectionRequests = await connectionApi.getPendings();
            if (connectionRequests.data.length > 0) {
                setHasConnectionNotification(true);
            }

            const chatMessages = await chatApi.getUnreadMessageCount();
            if (chatMessages.data.count > 0) {
                setHasChatNotification(true);
            }
        } catch (e) {
            console.error("Failed to fetch notifications", e);
        }
    }

    const initializeWebsocketConnection = async () => {
        if (!currentUser) return;

        try {
            let retries = 0;
            const maxRetries = 3;

            while (retries < maxRetries) {
                try {

                    await websocketService.connect();
                    await websocketService.subscribeToErrors(currentUser.userId, handleWebSocketError);
                    await websocketService.subscribeToPersonalChannel(handleNotification)

                    return;
                } catch (err) {
                    retries++;
                    if (err.message && err.message.includes('401')) {
                        setError('Your session has expired. Please log in again.');
                        return;
                    }
                    console.warn(`WebSocket connection attempt ${retries}/${maxRetries} failed:`, err);
                    if (retries < maxRetries) {
                        await new Promise(resolve => setTimeout(resolve, 1000 * retries));
                    }
                }
            }

            throw new Error('Failed to establish WebSocket connections after multiple attempts');
        } catch (error) {
            console.error('Error setting up WebSocket subscriptions:', error);
            setError('Failed to connect to chat service. Please refresh the page or try again later.');
        }

        websocketService.listActiveSubscriptions();
    }

    const handleNotification = async (notification) => {

        console.log("notification", notification);
        switch (notification.type) {
            case "CHAT_MESSAGE":
                setNewChatMessage(notification.data);
                if (locationRef.current.pathname !== "/chats") {
                    setHasChatNotification(true);
                }
                break;
            case "ONLINE_STATUS_UPDATE":
                setOnlineStatusUpdate(notification.data);
                break;
            case "CONNECTION_REQUEST":
                if (locationRef.current.pathname === "/pending_matches") {
                    setConnectionsRefreshTrigger(prev => prev + 1);
                }
                setHasConnectionNotification(true);
                break;
        }
    }

    const handleWebSocketError = (error) => {
        console.error('WebSocket error:', error);
        setError(error.message || "Websocket error");
    };

    const value = {
        hasChatNotification,
        setHasChatNotification,
        hasConnectionNotification,
        setHasConnectionNotification,
        connectionsRefreshTrigger,
        chatRefreshTrigger,
        onlineStatusUpdate,
        newChatMessage,
    }

    return (
        <notificationContext.Provider value={value}>
            {children}
        </notificationContext.Provider>
    );
}