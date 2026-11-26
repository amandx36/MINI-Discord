package com.CollageProject.collageDiscord.repository;

import com.CollageProject.collageDiscord.model.RoomMember;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoomMemberRepository extends MongoRepository<RoomMember, String> {
    
    Optional<RoomMember> findByRoomIdAndToken(String roomId, String token);
}
