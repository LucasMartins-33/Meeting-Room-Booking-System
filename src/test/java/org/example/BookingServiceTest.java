package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {

    private Clock fixedClock;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-11-20T08:00:00Z"), ZoneId.of("America/Fortaleza"));
        bookingService = new BookingService(fixedClock);
    }

    @Test
    void shouldThrowExceptionWhenStartTimeIsNull(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = null;
        LocalDateTime end = now.plusHours(2);

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );
        Assertions.assertEquals("Start and end times are required.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenEndTimeIsNull(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = null;

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );
        Assertions.assertEquals("Start and end times are required.", exception.getMessage());
    }

    @Test
    void shouldCreateBookingSuccessfully() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);

        // Act
        Booking result = bookingService.createBooking(1, "Lucas", start, end);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertNotNull(result.getUniqueId());
        Assertions.assertEquals(1, result.getRoomId());
        Assertions.assertEquals("Lucas", result.getOrganizerName());
        Assertions.assertEquals(BookingStatus.ACTIVE, result.getBookingStatus());
        assertEquals(1, bookingService.getBookings().size());

    }

    @Test
    void shouldGenerateUniqueIdsForDifferentBookings() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start1 = now.plusHours(1);
        LocalDateTime end1 = now.plusHours(2);

        LocalDateTime start2 = now.plusHours(2);
        LocalDateTime end2 = now.plusHours(3);

        // Act
        Booking firstBooking = bookingService.createBooking(1, "Lucas", start1, end1);
        Booking secondBooking = bookingService.createBooking(2, "Maria", start2, end2);

        // Assert
        Assertions.assertNotEquals(firstBooking.getUniqueId(), secondBooking.getUniqueId());

    }

    @Test
    void shouldThrowExceptionWhenRoomIdIsLessThanOne() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);
        int invalidRoomId = 0;

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        invalidRoomId, "Mary", start, end
                )
        );
        Assertions.assertEquals
                ("Invalid room ID value! Please enter a value from 1 to 3.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenRoomIdIsGreaterThanThree() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);
        int invalidRoomId = 4;

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        invalidRoomId, "Mary", start, end
                )
        );
        Assertions.assertEquals
                ("Invalid room ID value! Please enter a value from 1 to 3.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenTheOrganizerNameIsBlank() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);
        String invalidOrganizerName = " ";


        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, invalidOrganizerName, start, end
                )
        );
        Assertions.assertEquals(
                "The name cannot be left empty", exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenTheOrganizerNameIsNull() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);
        String invalidOrganizerName = null;

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, invalidOrganizerName, start, end
                )
        );
        Assertions.assertEquals(
                "The name cannot be left empty", exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenStartTimeIsInThePast(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(-1);
        LocalDateTime end = now.plusHours(2);

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );
        Assertions.assertEquals("Booking start time cannot be in the past", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenStartTimeIsAfterEndTime(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(2);
        LocalDateTime end = now.plusHours(1);

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );
        Assertions.assertEquals(
                "Booking start time must be strictly before end time", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenStartTimeIsEqualToTheEndTime(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(1);

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );
        Assertions.assertEquals(
                "Booking start time must be strictly before end time", exception.getMessage()
        );
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenRoomIsAlreadyBooked(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);

        bookingService.createBooking(1, "Lucas", start, end);

        // Act & Assert
        IllegalStateException exception = Assertions.assertThrows(
                IllegalStateException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );
        Assertions.assertEquals("The chosen room already has a scheduled time.", exception.getMessage());
    }

    @Test
    void shouldCreateBookingSuccessfullyWhenSameTimeButDifferentRoom(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);

        bookingService.createBooking(1, "Lucas", start, end);

        // Act
        Booking result = bookingService.createBooking(2, "Maria", start, end);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.getRoomId());
    }

    @Test
    void shouldCreateBookingSuccessfullyWhenStartTimeEqualsExistingEndTime(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start1 = now.plusHours(1);
        LocalDateTime end1 = now.plusHours(2);

        LocalDateTime start2 = now.plusHours(2);
        LocalDateTime end2 = now.plusHours(3);

        bookingService.createBooking(1, "Lucas", start1, end1);

        // Act
        Booking result = bookingService.createBooking(1, "Maria", start2, end2);

        // Assert
        Assertions.assertNotNull(result);
    }

    @Test
    void shouldCreateBookingSuccessfullyWhenEndTimeEqualsExistingStartTime(){
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start1 = now.plusHours(2);
        LocalDateTime end1 = now.plusHours(3);

        LocalDateTime start2 = now.plusHours(1);
        LocalDateTime end2 = now.plusHours(2);

        bookingService.createBooking(1, "Lucas", start1, end1);

        // Act
        Booking result = bookingService.createBooking(1, "Maria", start2, end2);

        // Assert
        Assertions.assertNotNull(result);
    }
}
