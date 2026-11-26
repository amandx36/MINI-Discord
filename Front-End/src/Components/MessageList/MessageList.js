import React from 'react';
import './MessageList.css';

const MessageList = ({ messages, messagesEndRef, loading }) => {
  return (
    <div className="message-list-container">
      {loading && (
        <div className="message-list-loading">Loading messages...</div>
      )}
      
      {!loading && messages?.length === 0 && (
        <div className="message-list-empty">No messages yet. Start the conversation!</div>
      )}
      
      {messages?.map?.((msg) => ( 
        <div 
          key={msg.id || `${msg.studentName}-${msg.timestamp}`}
          className={`message-list-item ${msg.type === 'JOIN' ? 'message-join' : 'message-chat'}`}
        >
          {msg.type === 'JOIN' ? (
            <div className="message-system">
              <span className="message-system-icon">🎉</span>
              <span className="message-system-text">{msg.content}</span>
            </div>
          ) : (
            <div className="message-user">
              <span className="message-sender">{msg.studentName}:</span>
              <span className="message-content">{msg.content}</span>
            </div>
          )}
          <span className="message-time">
            {new Date(msg.timestamp).toLocaleTimeString()}
          </span>
        </div>
      ))}
      
      {/* Invisible element for auto-scroll */}
      <div ref={messagesEndRef} />
    </div>
  );
};

export default MessageList;
