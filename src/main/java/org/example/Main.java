package org.example;

import java.util.List;

public class Main {

    public static String greeting(){
        return "Welcome to the meeting room reservation!";
    }

    public static void main(String[] args) {
        System.out.println(greeting());

        RoomService service = new RoomService();

        System.out.println(service.getRooms());

        try {
            int capacity = 4;
            List<Room> result = service.filterByCapacity(capacity);
            System.out.println("Find rooms for " + capacity + " people");
            for (Room room : result) {
                System.out.println(room.toString());
            }

        } catch (Exception e) {
            System.out.println("Capacity must be a positive integer");
        }

    }
}