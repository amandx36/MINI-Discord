package com.CollageProject.collageDiscord.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.CollageProject.collageDiscord.model.Message;

public interface MessageRepository extends MongoRepository<Message, String> {

    // Find all messages in a specific room, ordered by timestamp ascending
    List<Message> findByRoomIdOrderByTimestampAsc(String roomId);
    
}
