package com.CollageProject.collageDiscord.services;

import com.CollageProject.collageDiscord.dto.JoinRoomResponse;
import com.CollageProject.collageDiscord.dto.RoomListDTO;
import com.CollageProject.collageDiscord.model.Room;
import com.CollageProject.collageDiscord.model.RoomMember;
import com.CollageProject.collageDiscord.model.RoomType;
import com.CollageProject.collageDiscord.repository.RoomMemberRepository;
import com.CollageProject.collageDiscord.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoomMemberRepository roomMemberRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * List all rooms (id, name, type only - never expose passwordHash)
     */
    public List<RoomListDTO> listRooms() {
        return roomRepository.findAll().stream()
                .map(room -> new RoomListDTO(room.getId(), room.getName(), room.getType()))
                .collect(Collectors.toList());
    }

    /**
     * Join a room with userName and password
     * Returns JoinRoomResponse with roomId, roomName, and token (null for PUBLIC)
     */
    public JoinRoomResponse join(String roomId, String userName, String password) {
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        
        if (!roomOpt.isPresent()) {
            throw new RoomNotFoundException("Room not found");
        }

        Room room = roomOpt.get();

        // Validate userName
        if (userName == null || userName.trim().isEmpty()) {
            throw new InvalidUserNameException("Username cannot be blank");
        }
        if (userName.length() > 30) {
            throw new InvalidUserNameException("Username cannot be longer than 30 characters");
        }

        // PUBLIC room - no password required
        if (room.getType() == RoomType.PUBLIC) {
            return new JoinRoomResponse(room.getId(), room.getName(), null);
        }

        // PROTECTED room - password required
        if (room.getType() == RoomType.PROTECTED) {
            if (password == null || !passwordEncoder.matches(password, room.getPasswordHash())) {
                throw new WrongPasswordException("Wrong password");
            }

            // Create a RoomMember with a unique token
            String token = UUID.randomUUID().toString();
            RoomMember member = new RoomMember(room.getId(), userName, token);
            roomMemberRepository.save(member);

            return new JoinRoomResponse(room.getId(), room.getName(), token);
        }

        throw new RuntimeException("Unknown room type");
    }

    /**
     * Check if a user can access a room
     * PUBLIC rooms: always true
     * PROTECTED rooms: true only if a RoomMember with roomId and token exists
     */
    public boolean canAccess(String roomId, String token) {
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        
        if (!roomOpt.isPresent()) {
            return false;
        }

        Room room = roomOpt.get();

        // PUBLIC room - always accessible
        if (room.getType() == RoomType.PUBLIC) {
            return true;
        }

        // PROTECTED room - check if member exists with token
        if (room.getType() == RoomType.PROTECTED) {
            if (token == null) {
                return false;
            }
            return roomMemberRepository.findByRoomIdAndToken(roomId, token).isPresent();
        }

        return false;
    }

    // Custom exceptions
    public static class RoomNotFoundException extends RuntimeException {
        public RoomNotFoundException(String message) {
            super(message);
        }
    }

    public static class InvalidUserNameException extends RuntimeException {
        public InvalidUserNameException(String message) {
            super(message);
        }
    }

    public static class WrongPasswordException extends RuntimeException {
        public WrongPasswordException(String message) {
            super(message);
        }
    }
}
