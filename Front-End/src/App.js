import React, { useState, useEffect } from 'react';
import JoinPage from './Components/JoinPage/JoinPage';
import ChatPage from './Components/ChatPage/ChatPage';
import RoomSidebar from './Components/RoomSidebar/RoomSidebar';
import { useRoomChat } from './hooks/useRoomChat';
import './App.css';

function App() {
  // User state
  const [userName, setUserName] = useState('');
  const [isUserJoined, setIsUserJoined] = useState(false);
  
  // Room state
  const [activeRoomId, setActiveRoomId] = useState(null);
  const [activeRoomName, setActiveRoomName] = useState(null);
  const [roomTokens, setRoomTokens] = useState({}); // { roomId: token }
  
  // Message input state
  const [messageText, setMessageText] = useState('');
  
  // Use the custom hook for room chat
  const {
    messages,
    connectionStatus,
    loading,
    sendJoinMessage,
    sendChatMessage,
    messagesEndRef,
  } = useRoomChat(activeRoomId, roomTokens[activeRoomId], userName);

  // Send join message when entering a room
  useEffect(() => {
    if (activeRoomId && isUserJoined && connectionStatus === 'Connected') {
      sendJoinMessage();
    }
  }, [activeRoomId, isUserJoined, connectionStatus, sendJoinMessage]);

  // Handler for joining the app (entering display name)
  const handleJoinChat = () => {
    if (userName.trim()) {
      setIsUserJoined(true);
    }
  };

  // Handler for selecting a room from sidebar
  const handleRoomSelect = (roomId, roomName, token) => {
    // Store token if provided (for PROTECTED rooms)
    if (token) {
      setRoomTokens(prev => ({ ...prev, [roomId]: token }));
    }
    
    // Set active room
    setActiveRoomId(roomId);
    setActiveRoomName(roomName);
    
    // Clear message input when switching rooms
    setMessageText('');
  };

  // Handler for sending a message
  const handleSendMessage = () => {
    if (messageText.trim() && activeRoomId) {
      sendChatMessage(messageText);
      setMessageText('');
    }
  };

  // Handler for keyboard events (Enter key)
  const handleKeyPress = (event) => {
    if (event.key === 'Enter') {
      if (!isUserJoined) {
        handleJoinChat();
      } else if (activeRoomId) {
        handleSendMessage();
      }
    }
  };

  // Main render
  return (
    <div className="app-main-container">
      {!isUserJoined ? (
        // Show JoinPage if user hasn't entered their name yet
        <JoinPage
          userName={userName}
          setUserName={setUserName}
          onJoinChat={handleJoinChat}
          onKeyPress={handleKeyPress}
        />
      ) : (
        // Show chat interface with sidebar and chat area
        <div className="app-chat-layout">
          <RoomSidebar
            userName={userName}
            onRoomSelect={handleRoomSelect}
            activeRoomId={activeRoomId}
            roomTokens={roomTokens}
          />
          
          <ChatPage
            userName={userName}
            roomId={activeRoomId}
            roomName={activeRoomName}
            connectionStatus={connectionStatus}
            messages={messages}
            messagesEndRef={messagesEndRef}
            loading={loading}
            messageText={messageText}
            setMessageText={setMessageText}
            onSendMessage={handleSendMessage}
            onKeyPress={handleKeyPress}
          />
        </div>
      )}
    </div>
  );
}

export default App;
