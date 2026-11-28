package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class RoomServiceTest {
    private RoomService roomService;

    @BeforeEach
    void setUp() {
        roomService = new RoomService();
    }

    @Test
    void shouldReturnMatchingRoomsWhenCapacityIsFour(){
        // Arrange
        int requestedCapacity = 4;
        int expectedSize = 2;

        // Act
        List<Room> actualRooms = roomService.filterByCapacity(requestedCapacity);

        // Assert
        Assertions.assertEquals(expectedSize, actualRooms.size());
        Assertions.assertEquals("Maple", actualRooms.get(0).getName());
        Assertions.assertEquals("Cedar", actualRooms.get(1).getName());
    }
}
