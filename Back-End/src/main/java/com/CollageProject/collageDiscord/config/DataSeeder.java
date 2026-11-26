package com.CollageProject.collageDiscord.config;

import com.CollageProject.collageDiscord.model.Room;
import com.CollageProject.collageDiscord.model.RoomType;
import com.CollageProject.collageDiscord.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Value("${app.room.vault.password}")
    private String vaultPassword;

    @Value("${app.room.coreteam.password}")
    private String coreTeamPassword;

    @Override
    public void run(String... args) throws Exception {
        // Only seed if the rooms collection is empty
        if (roomRepository.count() == 0) {
            System.out.println("🌱 Seeding rooms data...");

            // Create 4 PUBLIC rooms
            roomRepository.save(new Room("general", RoomType.PUBLIC, null));
            roomRepository.save(new Room("random", RoomType.PUBLIC, null));
            roomRepository.save(new Room("help", RoomType.PUBLIC, null));
            roomRepository.save(new Room("gaming", RoomType.PUBLIC, null));

            // Create 2 PROTECTED rooms with hashed passwords
            String vaultPasswordHash = passwordEncoder.encode(vaultPassword);
            roomRepository.save(new Room("vault", RoomType.PROTECTED, vaultPasswordHash));

            String coreTeamPasswordHash = passwordEncoder.encode(coreTeamPassword);
            roomRepository.save(new Room("core-team", RoomType.PROTECTED, coreTeamPasswordHash));

            System.out.println("✅ Seeded 4 PUBLIC rooms: general, random, help, gaming");
            System.out.println("✅ Seeded 2 PROTECTED rooms: vault, core-team");
            System.out.println("🔐 Protected room passwords hashed using BCrypt");
        } else {
            System.out.println("ℹ️  Rooms collection already contains data. Skipping seed.");
        }
    }
}
