import { useState, useEffect, useRef, useCallback } from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { WEBSOCKET_URL, ROOMS_API } from '../utils/constants';

export const useRoomChat = (roomId, roomToken, userName) => {
  const [messages, setMessages] = useState([]);
  const [connectionStatus, setConnectionStatus] = useState('Disconnected');
  const [loading, setLoading] = useState(false);
  
  const clientRef = useRef(null);
  const subscriptionRef = useRef(null);
  const messageIdsRef = useRef(new Set()); // Track message IDs to prevent duplicates
  const messagesEndRef = useRef(null);

  // Auto-scroll to newest message
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // Initialize STOMP client once for the whole app
  useEffect(() => {
    if (!clientRef.current) {
      const client = new Client({
        webSocketFactory: () => new SockJS(WEBSOCKET_URL),
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
        
        onConnect: () => {
          setConnectionStatus('Connected');
          console.log('✅ WebSocket Connected');
        },
        
        onStompError: (error) => {
          console.error('❌ STOMP Error:', error);
          setConnectionStatus('Error');
        },
        
        onWebSocketClose: () => {
          console.log('🔌 WebSocket Closed');
          setConnectionStatus('Disconnected');
        },

        onWebSocketError: (error) => {
          console.error('❌ WebSocket Error:', error);
          setConnectionStatus('Error');
        },

        onDisconnect: () => {
          setConnectionStatus('Reconnecting');
        }
      });

      clientRef.current = client;
      client.activate();
    }

    return () => {
      // Don't deactivate on cleanup - keep connection alive for the app
      // Only deactivate when the app unmounts completely
    };
  }, []);

  // Load message history
  const loadHistory = useCallback(async (roomId, token) => {
    if (!roomId) return;

    try {
      setLoading(true);
      const headers = {};
      
      // Add token header if it exists (for PROTECTED rooms)
      if (token) {
        headers['X-Room-Token'] = token;
      }

      const response = await fetch(`${ROOMS_API}/${roomId}/messages`, {
        headers: headers,
      });

      if (!response.ok) {
        throw new Error('Failed to load message history');
      }

      const history = await response.json();
      
      // Clear message IDs tracker and add new messages
      messageIdsRef.current.clear();
      history.forEach(msg => {
        if (msg.id) {
          messageIdsRef.current.add(msg.id);
        }
      });
      
      setMessages(history);
    } catch (err) {
      console.error('Error loading message history:', err);
      setMessages([]);
    } finally {
      setLoading(false);
    }
  }, []);

  // Handle room changes
  useEffect(() => {
    if (!roomId || !clientRef.current) return;

    const client = clientRef.current;

    // Unsubscribe from old room
    if (subscriptionRef.current) {
      subscriptionRef.current.unsubscribe();
      subscriptionRef.current = null;
    }

    // Clear messages
    setMessages([]);
    messageIdsRef.current.clear();

    // Load message history
    loadHistory(roomId, roomToken);

    // Wait for connection before subscribing
    const subscribe = () => {
      if (client.connected) {
        const headers = {};
        
        // Add roomToken header for PROTECTED rooms
        if (roomToken) {
          headers.roomToken = roomToken;
        }

        try {
          const subscription = client.subscribe(
            `/topic/rooms/${roomId}`,
            (message) => {
              const newMessage = JSON.parse(message.body);
              
              // Skip duplicates based on message ID
              if (newMessage.id && messageIdsRef.current.has(newMessage.id)) {
                return;
              }
              
              if (newMessage.id) {
                messageIdsRef.current.add(newMessage.id);
              }
              
              setMessages((prev) => [...prev, newMessage]);
            },
            headers
          );

          subscriptionRef.current = subscription;
          console.log(`✅ Subscribed to room: ${roomId}`);
        } catch (err) {
          console.error('❌ Subscription error:', err);
        }
      } else {
        // Wait for connection
        setTimeout(subscribe, 100);
      }
    };

    subscribe();

    // Cleanup: unsubscribe when room changes or component unmounts
    return () => {
      if (subscriptionRef.current) {
        subscriptionRef.current.unsubscribe();
        subscriptionRef.current = null;
      }
    };
  }, [roomId, roomToken, loadHistory]);

  // Send join message
  const sendJoinMessage = useCallback(() => {
    const client = clientRef.current;
    if (!client || !client.connected || !roomId) return;

    const headers = {};
    if (roomToken) {
      headers.roomToken = roomToken;
    }

    client.publish({
      destination: `/app/rooms/${roomId}/join`,
      headers: headers,
      body: JSON.stringify({
        studentName: userName,
      }),
    });
  }, [roomId, roomToken, userName]);

  // Send chat message
  const sendChatMessage = useCallback((messageText) => {
    const client = clientRef.current;
    if (!client || !client.connected || !roomId) return;

    const headers = {};
    if (roomToken) {
      headers.roomToken = roomToken;
    }

    client.publish({
      destination: `/app/rooms/${roomId}/send`,
      headers: headers,
      body: JSON.stringify({
        studentName: userName,
        content: messageText,
      }),
    });
  }, [roomId, roomToken, userName]);

  return {
    messages,
    connectionStatus,
    loading,
    sendJoinMessage,
    sendChatMessage,
    messagesEndRef,
  };
};
