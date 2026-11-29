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
    void shouldKeepCatalogUnchangedWhenReturnedCollectionIsModified(){
        // Arrange
        List<Room> actualRooms = roomService.filterByCapacity(2);
        Room newRoom = new Room(4, "Birch", 10);

        // Act & Assert
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> actualRooms.add(newRoom)
        );

        List<Room> roomAfterAttempt = roomService.filterByCapacity(2);
        Assertions.assertEquals(3, roomAfterAttempt.size());
    }

    @Test
    void shouldReturnAllRoomsWhenCapacityIsTwo(){
        // Arrange
        int requestedCapacity = 2;
        int expectedSize = 3;

        // Act
        List<Room> actualRooms = roomService.filterByCapacity(requestedCapacity);

        // Assert
        Assertions.assertEquals(expectedSize, actualRooms.size());
        Assertions.assertEquals("Oak", actualRooms.get(0).getName());
        Assertions.assertEquals("Maple", actualRooms.get(1).getName());
        Assertions.assertEquals("Cedar", actualRooms.get(2).getName());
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

    @Test
    void shouldReturnMatchingRoomsWhenCapacityIsEight(){
        // Arrange
        int requestedCapacity = 8;
        int expectedSize = 1;

        // Act
        List<Room> actualRooms = roomService.filterByCapacity(requestedCapacity);

        // Assert
        Assertions.assertEquals(expectedSize, actualRooms.size());
        Assertions.assertEquals("Cedar", actualRooms.get(0).getName());
    }

    @Test
    void shouldReturnEmptyListWhenCapacityIsNineOrGreater() {
        // Arrange
        int requestedCapacity = 9;
        int expectedSize = 0;

        // Act
        List<Room> actualRooms = roomService.filterByCapacity(requestedCapacity);

        // Assert
        Assertions.assertEquals(expectedSize, actualRooms.size());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenCapacityIsZeroOrNegative() {
        // Arrange
        int invalidCapacity = 0;
        String expectedMessage = "Capacity must be a positive integer";

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> roomService.filterByCapacity(invalidCapacity));

        Assertions.assertEquals(expectedMessage, exception.getMessage());
    }
}
