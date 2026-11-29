package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RoomService {

    private final List<Room> rooms = new ArrayList<>();

    public RoomService() {
        rooms.add(new Room(1, "Oak", 2));
        rooms.add(new Room(2, "Maple", 4));
        rooms.add(new Room(3, "Cedar", 8));
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(this.rooms);
    }

    public boolean existsById(int roomId){
        for (Room room : rooms){
            if (room.getId() == roomId){
                return true;
            }
        }
        return false;
    }

    public List<Room> filterByCapacity(int capacity){

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive integer");
        }
        else {
            List<Room> result = new ArrayList<>();
            for (Room room : rooms) {
                if (room.getCapacity() >= capacity) {
                    result.add(room);
                }
            }
            return Collections.unmodifiableList(result);
        }
    }
}
