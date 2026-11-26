package com.CollageProject.collageDiscord.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.CollageProject.collageDiscord.dto.ChatMessageDTO;
import com.CollageProject.collageDiscord.model.Message;
import com.CollageProject.collageDiscord.repository.MessageRepository;

@Service
public class MessageService {
    
    @Autowired
    private MessageRepository messageRepository;

    /**
     * Save a JOIN message
     * Server sets type = JOIN and timestamp
     */
    public Message saveJoin(String roomId, String userName) {
        // Validate and trim userName
        if (userName == null || userName.trim().isEmpty()) {
            throw new InvalidMessageException("Username cannot be blank");
        }
        
        String trimmedName = userName.trim();
        
        if (trimmedName.length() > 30) {
            throw new InvalidMessageException("Username cannot be longer than 30 characters");
        }

        // Create JOIN message
        Message message = new Message();
        message.setRoomId(roomId);
        message.setStudentName(trimmedName);
        message.setContent(trimmedName + " joined the chat");
        message.setType(Message.MessageType.JOIN);
        message.setTimestamp(LocalDateTime.now()); // Server sets timestamp

        return messageRepository.save(message);
    }

    /**
     * Save a CHAT message
     * Server sets type = CHAT and timestamp
     */
    public Message saveChat(String roomId, ChatMessageDTO dto) {
        // Validate and trim userName
        if (dto.getStudentName() == null || dto.getStudentName().trim().isEmpty()) {
            throw new InvalidMessageException("Username cannot be blank");
        }
        
        String trimmedName = dto.getStudentName().trim();
        
        if (trimmedName.length() > 30) {
            throw new InvalidMessageException("Username cannot be longer than 30 characters");
        }

        // Validate and trim content
        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new InvalidMessageException("Message content cannot be blank");
        }
        
        String trimmedContent = dto.getContent().trim();
        
        if (trimmedContent.length() > 500) {
            throw new InvalidMessageException("Message content cannot be longer than 500 characters");
        }

        // Create CHAT message
        Message message = new Message();
        message.setRoomId(roomId);
        message.setStudentName(trimmedName);
        message.setContent(trimmedContent);
        message.setType(Message.MessageType.CHAT);
        message.setTimestamp(LocalDateTime.now()); // Server sets timestamp

        return messageRepository.save(message);
    }

    /**
     * Get message history for a room
     * Returns messages in ascending timestamp order
     */
    public List<Message> history(String roomId) {
        return messageRepository.findByRoomIdOrderByTimestampAsc(roomId);
    }

    // Custom exception
    public static class InvalidMessageException extends RuntimeException {
        public InvalidMessageException(String message) {
            super(message);
        }
    }
}
