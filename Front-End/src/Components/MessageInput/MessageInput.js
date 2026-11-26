import React from 'react';
import './MessageInput.css';

// MessageInput Component - Handles message composition and sending
const MessageInput = ({ messageText, setMessageText, onSendMessage, onKeyPress, userName, disabled }) => {
  return (
    <div className="message-input-container">
      <input
        type="text"
        className="message-input-field"
        placeholder={disabled ? "Select a room to start chatting..." : `Type a message, ${userName}...`}
        value={messageText}
        onChange={(e) => setMessageText(e.target.value)}
        onKeyPress={onKeyPress}
        disabled={disabled}
      />
      
      <button 
        className="message-send-button"
        onClick={onSendMessage}
        disabled={!messageText.trim() || disabled}
      >
        Send
      </button>
    </div>
  );
};

export default MessageInput;
