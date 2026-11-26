package com.CollageProject.collageDiscord.dto;

public class JoinRoomRequest {
    
    private String userName;
    private String password;

    // Constructors
    public JoinRoomRequest() {
    }

    public JoinRoomRequest(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }

    // Getters and Setters
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
