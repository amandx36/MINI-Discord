package com.CollageProject.collageDiscord.dto;

public class ChatMessageDTO {
    
    private String studentName;
    private String content;

    // Constructors
    public ChatMessageDTO() {
    }

    public ChatMessageDTO(String studentName, String content) {
        this.studentName = studentName;
        this.content = content;
    }

    // Getters and Setters
    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
