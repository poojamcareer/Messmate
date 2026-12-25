package com.messmate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// Creates the 15 rooms (101-105, 201-205, 301-305) the first time the app starts.
// This runs in every environment, because the hostel always needs its rooms.
@Component
@Order(1)
public class RoomSeeder implements CommandLineRunner {

    private final RoomRepository roomRepository;

    public RoomSeeder(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public void run(String... args) {
        if (roomRepository.count() > 0) {
            return;
        }
        for (int floor = 1; floor <= 3; floor++) {
            for (int n = 1; n <= 5; n++) {
                Room room = new Room();
                room.setRoomNo(String.valueOf(floor * 100 + n));
                room.setFloor(floor);
                room.setCapacity(5);
                roomRepository.save(room);
            }
        }
    }
}
