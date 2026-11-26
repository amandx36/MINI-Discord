package com.CollageProject.collageDiscord.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.CollageProject.collageDiscord.dto.ChatMessageDTO;
import com.CollageProject.collageDiscord.model.Message;
import com.CollageProject.collageDiscord.services.MessageService;

@Controller
public class ChatController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Handle user joining a room
     * Endpoint: /app/rooms/{roomId}/join
     * Broadcasts to: /topic/rooms/{roomId}
     */
    @MessageMapping("/rooms/{roomId}/join")
    public void joinRoom(
            @DestinationVariable String roomId,
            ChatMessageDTO dto) {
        
        try {
            // Save JOIN message
            Message savedMessage = messageService.saveJoin(roomId, dto.getStudentName());
            
            System.out.println("User joined room " + roomId + ": " + savedMessage.getStudentName());
            
            // Broadcast to all subscribers of this room
            messagingTemplate.convertAndSend("/topic/rooms/" + roomId, savedMessage);
            
        } catch (MessageService.InvalidMessageException e) {
            System.err.println("Invalid join message: " + e.getMessage());
        }
    }

    /**
     * Handle sending a chat message in a room
     * Endpoint: /app/rooms/{roomId}/send
     * Broadcasts to: /topic/rooms/{roomId}
     */
    @MessageMapping("/rooms/{roomId}/send")
    public void sendMessage(
            @DestinationVariable String roomId,
            ChatMessageDTO dto) {
        
        try {
            // Save CHAT message
            Message savedMessage = messageService.saveChat(roomId, dto);
            
            System.out.println("Message sent in room " + roomId + ": " + 
                    savedMessage.getStudentName() + " - " + savedMessage.getContent());
            
            // Broadcast to all subscribers of this room
            messagingTemplate.convertAndSend("/topic/rooms/" + roomId, savedMessage);
            
        } catch (MessageService.InvalidMessageException e) {
            System.err.println("Invalid message: " + e.getMessage());
        }
    }
}
