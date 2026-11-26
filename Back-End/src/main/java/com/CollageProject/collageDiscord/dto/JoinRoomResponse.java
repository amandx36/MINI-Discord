package com.CollageProject.collageDiscord.dto;

public class JoinRoomResponse {
    
    private String roomId;
    private String roomName;
    private String token;

    // Constructors
    public JoinRoomResponse() {
    }

    public JoinRoomResponse(String roomId, String roomName, String token) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.token = token;
    }

    // Getters and Setters
    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
