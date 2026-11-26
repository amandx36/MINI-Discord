package com.CollageProject.collageDiscord.controller;

import com.CollageProject.collageDiscord.dto.ErrorResponse;
import com.CollageProject.collageDiscord.dto.JoinRoomRequest;
import com.CollageProject.collageDiscord.dto.JoinRoomResponse;
import com.CollageProject.collageDiscord.dto.RoomListDTO;
import com.CollageProject.collageDiscord.model.Message;
import com.CollageProject.collageDiscord.services.MessageService;
import com.CollageProject.collageDiscord.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @Autowired
    private MessageService messageService;

    /**
     * GET /api/rooms
     * Returns list of all rooms with id, name, and type only
     */
    @GetMapping
    public ResponseEntity<List<RoomListDTO>> listRooms() {
        List<RoomListDTO> rooms = roomService.listRooms();
        return ResponseEntity.ok(rooms);
    }

    /**
     * POST /api/rooms/{id}/join
     * Join a room with userName and optional password
     */
    @PostMapping("/{id}/join")
    public ResponseEntity<?> joinRoom(
            @PathVariable("id") String roomId,
            @RequestBody JoinRoomRequest request) {
        
        try {
            JoinRoomResponse response = roomService.join(
                    roomId, 
                    request.getUserName(), 
                    request.getPassword()
            );
            return ResponseEntity.ok(response);

        } catch (RoomService.RoomNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));

        } catch (RoomService.InvalidUserNameException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));

        } catch (RoomService.WrongPasswordException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("An error occurred: " + e.getMessage()));
        }
    }

    /**
     * GET /api/rooms/{roomId}/messages
     * Get message history for a room
     * For PROTECTED rooms, requires X-Room-Token header
     */
    @GetMapping("/{roomId}/messages")
    public ResponseEntity<?> getMessages(
            @PathVariable("roomId") String roomId,
            @RequestHeader(value = "X-Room-Token", required = false) String token) {
        
        // Validate access
        if (!roomService.canAccess(roomId, token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Access denied to this room"));
        }

        // Return message history
        List<Message> messages = messageService.history(roomId);
        return ResponseEntity.ok(messages);
    }
}
