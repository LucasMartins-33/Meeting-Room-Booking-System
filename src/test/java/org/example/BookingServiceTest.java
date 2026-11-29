package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.*;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {

    private Clock fixedClock;
    private LocalDate today;
    private LocalDate yesterday;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-11-20T08:00:00Z"), ZoneId.of("UTC"));
        today = LocalDate.now(fixedClock);
        yesterday = LocalDate.now(fixedClock).minusDays(1);
        bookingService = new BookingService(fixedClock);
    }

    @Test
    void shouldThrowExceptionWhenStartTimeIsNull(){
        // Arrange
        LocalDateTime start = null;
        LocalDateTime end = today.atTime(10, 0);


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
        LocalDateTime start = today.atTime(9, 0);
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
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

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
        LocalDateTime start1 = today.atTime(10, 0);
        LocalDateTime end1 = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(11, 0);
        LocalDateTime end2 = today.atTime(12, 0);

        // Act
        Booking firstBooking = bookingService.createBooking(1, "Lucas", start1, end1);
        Booking secondBooking = bookingService.createBooking(2, "Maria", start2, end2);

        // Assert
        Assertions.assertNotEquals(firstBooking.getUniqueId(), secondBooking.getUniqueId());

    }

    @Test
    void shouldThrowExceptionWhenRoomIdIsLessThanOne() {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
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
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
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
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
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
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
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
        LocalDateTime start = yesterday.atTime(10, 0);
        LocalDateTime end = yesterday.atTime(11, 0);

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
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(9, 0);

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
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(10, 0);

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

    @ParameterizedTest(name = "new interval {0} - {1} conflicts with 10:00 - 11:00")
    @CsvSource({
            "09:30, 10:30",
            "10:15, 10:45",
            "09:00, 12:00",
            "10:00, 11:00"
    })
    void shouldThrowIllegalStateExceptionWhenRoomIsAlreadyBooked(LocalTime newStartTime, LocalTime newEndTime){
        // Arrange
        LocalDateTime existingStart = today.atTime(10, 0);
        LocalDateTime existingEnd = today.atTime(11, 0);

        bookingService.createBooking(1, "Lucas", existingStart, existingEnd);

        // Act & Assert
        IllegalStateException exception = Assertions.assertThrows(
                IllegalStateException.class, () -> bookingService.createBooking(
                        1, "Maria", existingStart, existingEnd
                )
        );
        Assertions.assertEquals("The chosen room already has a scheduled time.", exception.getMessage());
    }

    @Test
    void shouldCreateBookingSuccessfullyWhenSameTimeButDifferentRoom(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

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
        LocalDateTime start1 = today.atTime(10, 0);
        LocalDateTime end1 = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(11, 0);
        LocalDateTime end2 = today.atTime(12, 0);

        bookingService.createBooking(1, "Lucas", start1, end1);

        // Act
        Booking result = bookingService.createBooking(1, "Maria", start2, end2);

        // Assert
        Assertions.assertNotNull(result);
    }

    @Test
    void shouldCreateBookingSuccessfullyWhenEndTimeEqualsExistingStartTime(){
        // Arrange
        LocalDateTime start1 = today.atTime(10, 0);
        LocalDateTime end1 = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(9, 0);
        LocalDateTime end2 = today.atTime(10, 0);


        bookingService.createBooking(1, "Lucas", start1, end1);

        // Act
        Booking result = bookingService.createBooking(1, "Maria", start2, end2);

        // Assert
        Assertions.assertNotNull(result);
    }

    @Test
    void shouldNotAddBookingWhenItOverlapsExistingBooking() {
        // Arrange
        LocalDateTime start1 = today.atTime(10, 0);
        LocalDateTime end1 = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(10, 30);
        LocalDateTime end2 = today.atTime(11, 30);

        bookingService.createBooking(1, "Maria", start1, end1);

        // Act & Assert
        Assertions.assertThrows(
                IllegalStateException.class, () -> bookingService.createBooking(
                        1, "Lucas", start2, end2
                )
        );
        Assertions.assertEquals(1, bookingService.getBookings().size());
    }

    @Test
    void shouldNotAddBookingWhenStartTimeIsNull() {
        // Arrange
        LocalDateTime start1 = today.atTime(10, 0);
        LocalDateTime end1 = today.atTime(11, 0);

        LocalDateTime start2 = null;
        LocalDateTime end2 = today.atTime(11, 30);

        bookingService.createBooking(1, "Maria", start1, end1);

        // Act & Assert
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        2, "Lucas", start2, end2
                )
        );
        Assertions.assertEquals(1, bookingService.getBookings().size());
    }
}
