package com.CollageProject.collageDiscord.config;

import com.CollageProject.collageDiscord.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RoomGuardInterceptor implements ChannelInterceptor {

    @Autowired
    private RoomService roomService;

    // Pattern to extract roomId from /topic/rooms/{roomId} or /app/rooms/{roomId}/...
    private static final Pattern TOPIC_PATTERN = Pattern.compile("^/topic/rooms/([^/]+)");
    private static final Pattern APP_PATTERN = Pattern.compile("^/app/rooms/([^/]+)");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        StompCommand command = accessor.getCommand();

        // Only intercept SUBSCRIBE and SEND commands
        if (command == null) {
            return message;
        }

        String destination = accessor.getDestination();
        if (destination == null) {
            return message;
        }

        String roomId = null;

        // Check if subscribing to a room topic
        if (command == StompCommand.SUBSCRIBE && destination.startsWith("/topic/rooms/")) {
            Matcher matcher = TOPIC_PATTERN.matcher(destination);
            if (matcher.find()) {
                roomId = matcher.group(1);
            }
        }

        // Check if sending to a room endpoint
        if (command == StompCommand.SEND && destination.startsWith("/app/rooms/")) {
            Matcher matcher = APP_PATTERN.matcher(destination);
            if (matcher.find()) {
                roomId = matcher.group(1);
            }
        }

        // If we found a roomId, validate access
        if (roomId != null) {
            String token = extractRoomToken(accessor);
            
            if (!roomService.canAccess(roomId, token)) {
                System.err.println("❌ Access denied to room " + roomId + 
                        " (token: " + (token != null ? "present" : "null") + ")");
                throw new MessageDeliveryException("Forbidden: Access denied to this room");
            }
            
            System.out.println("✅ Access granted to room " + roomId + 
                    " (token: " + (token != null ? "present" : "null") + ")");
        }

        return message;
    }

    /**
     * Extract the roomToken from native headers
     * Clients should send this as a custom STOMP header
     */
    private String extractRoomToken(StompHeaderAccessor accessor) {
        // Try to get from native headers
        List<String> tokenHeaders = accessor.getNativeHeader("roomToken");
        if (tokenHeaders != null && !tokenHeaders.isEmpty()) {
            return tokenHeaders.get(0);
        }
        return null;
    }
}
