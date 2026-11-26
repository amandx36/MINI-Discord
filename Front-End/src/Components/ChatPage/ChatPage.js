import React from 'react';
import ChatHeader from '../ChatHeader/ChatHeader';
import MessageList from '../MessageList/MessageList';
import MessageInput from '../MessageInput/MessageInput';
import './ChatPage.css';

// ChatPage component - Main container for the chat interface
const ChatPage = ({ 
  userName,
  roomId,
  roomName,
  connectionStatus,
  messages,
  messagesEndRef,
  loading,
  messageText,
  setMessageText,
  onSendMessage,
  onKeyPress
}) => {
  return (
    <div className="chat-page-container">
      {/* Header section - shows room name, connection status, and user info */}
      <ChatHeader 
        userName={userName} 
        connectionStatus={connectionStatus}
        roomName={roomName}
      />
      
      {/* Middle section - displays all chat messages */}
      <MessageList 
        messages={messages} 
        messagesEndRef={messagesEndRef}
        loading={loading}
      />
      
      {/* Bottom section - input field and send button */}
      <MessageInput
        messageText={messageText}
        setMessageText={setMessageText}
        onSendMessage={onSendMessage}
        onKeyPress={onKeyPress}
        userName={userName}
        disabled={!roomId || connectionStatus !== 'Connected'}
      />
    </div>
  );
};

export default ChatPage;
