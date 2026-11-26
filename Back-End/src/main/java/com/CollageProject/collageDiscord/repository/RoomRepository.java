package com.CollageProject.collageDiscord.repository;

import com.CollageProject.collageDiscord.model.Room;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoomRepository extends MongoRepository<Room, String> {
    
    Optional<Room> findByName(String name);
}
