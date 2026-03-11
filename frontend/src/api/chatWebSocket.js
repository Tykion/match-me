// src/api/chatWebSocket.js
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

class WebSocketService {
    constructor() {
        this.stompClient = null;
        this.connected = false;
        this.subscriptions = new Map();
        this.connectionPromise = null;
        this.reconnectAttempts = 0;
        this.maxReconnectAttempts = 5;
        this.reconnectTimeout = null;
    }

    connect() {
        if (this.connectionPromise) {
            return this.connectionPromise;
        }

        // Check for token before even trying to connect
        const token = localStorage.getItem('token');
        // for testing
        //const token = 'invalidjwttoken'
        if (!token) {
            console.error('No authentication token available');
            return Promise.reject(new Error('Authentication token missing'));
        }

        this.connectionPromise = new Promise((resolve, reject) => {
            // Clear any previous connection
            if (this.stompClient) {
                try {
                    this.stompClient.disconnect();
                } catch (err) {
                    console.warn('Error disconnecting previous client', err);
                }
                this.stompClient = null;
            }

            // Create new connection using a factory function with token in headers instead of URL
            const socketFactory = () => new SockJS('http://localhost:8080/ws');
            this.stompClient = Stomp.over(socketFactory);

            // Disable or customize debug logging from STOMP
            this.stompClient.debug = () => {}; // or console.log if you want debug output

            // Add connection timeout
            const connectionTimeout = setTimeout(() => {
                if (!this.connected) {
                    const timeoutError = new Error('WebSocket connection timeout');
                    reject(timeoutError);
                    this.connectionPromise = null;
                    this.handleReconnect();
                }
            }, 10000); // 10 second timeout

            // Add token to connect headers instead of URL params
            const headers = {
                'Authorization': `Bearer ${token}`
            };

            this.stompClient.connect(
                headers,
                () => {
                    clearTimeout(connectionTimeout);
                    this.connected = true;
                    this.reconnectAttempts = 0;
                    console.log('WebSocket connection established');

                    // Add error handler
                    this.stompClient.onError = (error) => {
                        console.error('STOMP error:', error);
                        this.handleConnectionError(error);
                    };

                    resolve(this.stompClient);
                },
                (error) => {
                    clearTimeout(connectionTimeout);
                    console.error('WebSocket connection error:', error);

                    // Check if error is due to expired token
                    if (error.headers && error.headers.message &&
                        (error.headers.message.includes('expired') ||
                            error.headers.message.includes('Invalid token'))) {
                        console.error('Token appears to be expired or invalid');
                        // Could trigger a refresh token flow here
                    }

                    this.connected = false;
                    this.connectionPromise = null;
                    reject(error);
                    this.handleReconnect();
                }
            );
        });

        return this.connectionPromise;
    }

    handleConnectionError(error) {
        this.connected = false;
        this.connectionPromise = null;

        // Notify all subscribers about the error
        this.subscriptions.forEach((subscription) => {
            try {
                if (subscription.onError) {
                    subscription.onError(error);
                }
            } catch (err) {
                console.error('Error notifying subscriber:', err);
            }
        });

        this.handleReconnect();
    }

    handleReconnect() {
        // Clear any existing reconnect timeout
        if (this.reconnectTimeout) {
            clearTimeout(this.reconnectTimeout);
        }

        if (this.reconnectAttempts < this.maxReconnectAttempts) {
            this.reconnectAttempts++;
            const delay = Math.min(1000 * Math.pow(2, this.reconnectAttempts), 30000); // Exponential backoff with max 30s

            console.log(`Attempting to reconnect in ${delay}ms (attempt ${this.reconnectAttempts})`);

            this.reconnectTimeout = setTimeout(() => {
                console.log(`Reconnecting... (attempt ${this.reconnectAttempts})`);
                this.connect()
                    .then(() => this.resubscribeAll())
                    .catch(err => console.error('Reconnection failed:', err));
            }, delay);
        } else {
            console.error('Max reconnection attempts reached');
        }
    }

    async resubscribeAll() {
        const oldSubscriptions = new Map(this.subscriptions);
        this.subscriptions.clear();

        // Resubscribe to all previous topics
        for (const [destination, subscription] of oldSubscriptions) {
            try {
                if (subscription.callback) {
                    await this.subscribe(destination, subscription.callback);
                }
            } catch (err) {
                console.error(`Error resubscribing to ${destination}:`, err);
            }
        }
    }

    async disconnect() {
        // Clear reconnect timeout if it exists
        if (this.reconnectTimeout) {
            clearTimeout(this.reconnectTimeout);
            this.reconnectTimeout = null;
        }

        if (this.stompClient && this.connected) {
            // Unsubscribe from all topics
            this.subscriptions.forEach((subscription) => {
                try {
                    if (subscription.id) {
                        this.stompClient.unsubscribe(subscription.id);
                    }
                } catch (err) {
                    console.warn('Error unsubscribing:', err);
                }
            });
            this.subscriptions.clear();

            try {
                await this.stompClient.disconnect();
            } catch (err) {
                console.warn('Error during disconnect:', err);
            }

            this.connected = false;
            this.connectionPromise = null;
            console.log('WebSocket disconnected');
        }
    }

    async subscribe(destination, callback) {
        try {
            if (this.subscriptions.has(destination)) {
                console.log("Already subscribed to: " + destination);
                return this.subscriptions.get(destination);
            }

            const client = await this.connect();

            // Store callback even before subscribing
            const subscriptionData = {
                callback,
                id: null
            };
            this.subscriptions.set(destination, subscriptionData);

            // Subscribe with error handling
            const subscription = client.subscribe(destination, (message) => {
                // console.log(`Message received on: ${destination}:`, message.body);
                try {
                    const parsedMessage = JSON.parse(message.body);
                    // console.log(`Parsed message on: ${destination}:`, parsedMessage);
                    callback(parsedMessage);
                } catch (error) {
                    console.error(`Error processing message from ${destination}:`, error);
                    console.error(`Raw message body:`, message.body);
                }
            }, { id: `sub-${Date.now()}-${Math.random().toString(36).substr(2, 9)}` });

            // Update with actual subscription ID
            subscriptionData.id = subscription.id;
            subscriptionData.subscription = subscription;

            // console.log(`Successfully subscribed to: ${destination} (ID: ${subscription.id})`);
            return subscription;
        } catch (error) {
            console.error(`Error subscribing to ${destination}:`, error);
            this.subscriptions.delete(destination);
            throw error;
        }
    }

    listActiveSubscriptions() {
        console.log("=== ACTIVE WS SUBSCRIPTIONS ===")
        this.subscriptions.forEach((subscription, destination) => {
            console.log(`${destination} -> ${subscription.id || "PENDING"}`);
        })
        console.log(`Total subscriptions: ${this.subscriptions.size}`)
    }

    async unsubscribe(destination) {
        const subscription = this.subscriptions.get(destination);
        if (subscription && subscription.id && this.stompClient && this.connected) {
            try {
                this.stompClient.unsubscribe(subscription.id);
            } catch (err) {
                console.warn(`Error unsubscribing from ${destination}:`, err);
            }
        }
        this.subscriptions.delete(destination);
    }

    async send(destination, body) {
        try {
            const client = await this.connect();
            client.send(destination, {}, JSON.stringify(body));
        } catch (error) {
            console.error(`Error sending message to ${destination}:`, error);
            throw error;
        }
    }

    // Helper methods for chat-specific subscriptions
    async subscribeToChatMessages(chatId, callback) {
        return this.subscribe(`/topic/chat/${chatId}`, callback);
    }

    async subscribeToTypingStatus(chatId, callback) {
        return this.subscribe(`/topic/chat/${chatId}/typing`, callback);
    }

    async subscribeToReadStatus(chatId, callback) {
        return this.subscribe(`/topic/chat/${chatId}/read`, callback);
    }

    async subscribeToPersonalChannel(callback) {
        return this.subscribe(`/user/queue/notifications`, callback);
    }

    async subscribeToErrors(userId, callback) {
        return this.subscribe(`/queue/errors/${userId}`, callback);
    }

    // Sending messages
    async sendChatMessage(chatId, senderId, content) {
        return this.send(`/app/chat/${chatId}/send`, {
            senderId,
            content
        });
    }

    async updateTypingStatus(chatId, userId, isTyping) {
        return this.send(`/app/chat/${chatId}/typing`, {
            userId,
            isTyping
        });
    }

    async createNewChat(connectionId) {
        return this.send(`/app/chat.create`, {
            connectionId
        });
    }

    // Check connection status
    isConnected() {
        return this.connected;
    }

    // Force reconnect with token refresh
    async forceReconnect() {
        await this.disconnect();
        this.reconnectAttempts = 0;

        // Check if token needs refreshing - could add token refreshing logic here
        const token = localStorage.getItem('token');
        if (!token) {
            return Promise.reject(new Error('Authentication token missing'));
        }

        return this.connect().then(() => this.resubscribeAll());
    }
}

export const websocketService = new WebSocketService();
export default websocketService;