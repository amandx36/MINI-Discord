package com.CollageProject.collageDiscord.dto;

import com.CollageProject.collageDiscord.model.RoomType;

public class RoomListDTO {
    
    private String id;
    private String name;
    private RoomType type;

    // Constructors
    public RoomListDTO() {
    }

    public RoomListDTO(String id, String name, RoomType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public RoomType getType() {
        return type;
    }

    public void setType(RoomType type) {
        this.type = type;
    }
}
