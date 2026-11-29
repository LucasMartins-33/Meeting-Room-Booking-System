package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {

    private Clock fixedClock;
    private LocalDate today;
    private LocalDate yesterday;
    private BookingService bookingService;
    private RoomService roomService;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-11-20T08:00:00Z"), ZoneId.of("UTC"));
        today = LocalDate.now(fixedClock);
        yesterday = LocalDate.now(fixedClock).minusDays(1);
        roomService = new RoomService();
        bookingService = new BookingService(fixedClock, roomService);
    }

    @ParameterizedTest(name = "Should throw exception when start={0} or end={1}")
    @CsvSource(value = {
            "null, 10:00",
            "09:00, null",
            "null, null"
    }, nullValues = "null")
    void shouldThrowExceptionWhenStartOrEndTimeIsNull(LocalTime startTime, LocalTime endTime) {
        // Arrange
        LocalDateTime start = (startTime != null) ? today.atTime(startTime) : null;
        LocalDateTime end = (endTime != null) ? today.atTime(endTime) : null;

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

    @ParameterizedTest(name = "The ID {0} is invalid, as it exceeds the accepted limits")
    @ValueSource(ints = {-1, 0, 4, 10})
    void shouldThrowExceptionWhenRoomIdIsOutOfRange(int invalidRoomId) {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
        ;

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        invalidRoomId, "Mary", start, end
                )
        );
        Assertions.assertEquals
                ("Invalid room ID value! Please enter a valid ID.", exception.getMessage());
    }

    @ParameterizedTest(name = "Should throw exception when organizer is invalid: [{0}]")
    @CsvSource(value = {
            "''",
            "' '",
            "null"
    }, nullValues = "null")
    void shouldThrowExceptionWhenTheOrganizerNameIsBlankOrNull(String invalidOrganizerName) {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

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
    void shouldThrowExceptionWhenStartTimeIsInThePast() {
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

    @ParameterizedTest(name = "Should throw exception when start={0} and end={1}")
    @CsvSource({
            "10:00, 09:00",
            "10:00, 10:00"
    })
    void shouldThrowExceptionWhenBookingTimeIsInvalid(LocalTime startTime, LocalTime endTime) {
        // Arrange
        LocalDateTime start = today.atTime(startTime);
        LocalDateTime end = today.atTime(endTime);

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );
        Assertions.assertEquals(
                "Booking start time must be strictly before end time", exception.getMessage());
    }

    @ParameterizedTest(name = "new interval {0} - {1} conflicts with 10:00 - 11:00")
    @CsvSource({
            "09:30, 10:30",
            "10:15, 10:45",
            "09:00, 12:00",
            "10:00, 11:00"
    })
    void shouldThrowIllegalStateExceptionWhenRoomIsAlreadyBooked(LocalTime newStartTime, LocalTime newEndTime) {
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

    @ParameterizedTest(name = "Should create booking for room {3} ({4}-{5}) alongside existing room {0} ({1}-{2})")
    @CsvSource({
            "1, 10:00, 11:00, 2, 10:00, 11:00",
            "1, 10:00, 11:00, 1, 11:00, 12:00",
            "1, 10:00, 11:00, 1, 09:00, 10:00"
    })
    void shouldCreateBookingSuccessfullyWhenNoConflict(int existingRoomId, LocalTime existingStartTime, LocalTime existingEndTime,
                                                       int newRoomId, LocalTime newStartTime, LocalTime newEndTime) {
        // Arrange
        LocalDateTime existingStart = today.atTime(existingStartTime);
        LocalDateTime existingEnd = today.atTime(existingEndTime);

        bookingService.createBooking(existingRoomId, "Lucas", existingStart, existingEnd);

        LocalDateTime newStart = today.atTime(newStartTime);
        LocalDateTime newEnd = today.atTime(newEndTime);

        // Act
        Booking result = bookingService.createBooking(newRoomId, "Maria", newStart, newEnd);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(newRoomId, result.getRoomId());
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

    @Test
    void shouldFindExistingBookingWithCorrectFields() {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
        Booking created = bookingService.createBooking(1, "Maria", start, end);

        // Act
        Optional<Booking> result = bookingService.searchById(created.getUniqueId());

        // Assert
        Assertions.assertTrue(result.isPresent());
        Booking found = result.get();
        Assertions.assertEquals(created.getUniqueId(), found.getUniqueId());
        Assertions.assertEquals(1, found.getRoomId());
        Assertions.assertEquals("Maria", found.getOrganizerName());
        Assertions.assertEquals(start, found.getStartTime());
        Assertions.assertEquals(end, found.getEndTime());
        Assertions.assertEquals(BookingStatus.ACTIVE, found.getBookingStatus());
    }

    @Test
    void shouldReturnEmptyWhenBookingIdDoesNotExist() {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
        bookingService.createBooking(1, "Maria", start, end);
        String unknownId = "unknown-id";

        // Act
        Optional<Booking> result = bookingService.searchById(unknownId);

        // Assert
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenRoomHasNoBookings() {
        // Arrange

        // Act
        List<Booking> bookingHistory = bookingService.findByRoomId(1);

        // Assert
        Assertions.assertTrue(bookingHistory.isEmpty());
    }

    @ParameterizedTest(name = "findByRoomId rejects unknown room ID {0}")
    @ValueSource(ints = {-1, 0, 4, 10})
    void shouldThrowExceptionWhenFindingBookingsOfUnknownRoom(int invalidRoomId) {
        // Arrange

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.findByRoomId(invalidRoomId)
        );
        Assertions.assertEquals
                ("The room ID was not found.", exception.getMessage());
    }

    @Test
    void shouldReturnOnlyBookingsOfRequestedRoom() {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(12, 0);
        LocalDateTime end2 = today.atTime(13, 0);

        Booking bookingRoom1A = bookingService.createBooking(1, "Maria", start, end);
        Booking bookingRoom1B = bookingService.createBooking(1, "Alex", start2, end2);
        Booking bookingRoom3 = bookingService.createBooking(3, "Lucas", start, end);

        // Act
        List<Booking> filteringBookingRoom = bookingService.findByRoomId(1);

        // Assert
        List<String> filteredBookingIds = filteringBookingRoom.stream()
                .map(booking -> booking.getUniqueId())
                .toList();
        Assertions.assertTrue(filteredBookingIds.contains(bookingRoom1A.getUniqueId()));
        Assertions.assertTrue(filteredBookingIds.contains(bookingRoom1B.getUniqueId()));
        Assertions.assertFalse(filteredBookingIds.contains(bookingRoom3.getUniqueId()));
        Assertions.assertEquals(2, filteringBookingRoom.size());

        for (Booking booking : filteringBookingRoom) {
            Assertions.assertEquals(1, booking.getRoomId());
        }
    }

    @Test
    void shouldReturnBookingsOrderedByStartTime() {
        // Arrange
        LocalDateTime start1 = today.atTime(17, 0);
        LocalDateTime end1 = today.atTime(18, 0);

        LocalDateTime start2 = today.atTime(12, 0);
        LocalDateTime end2 = today.atTime(13, 0);

        LocalDateTime start3 = today.atTime(10, 0);
        LocalDateTime end3 = today.atTime(11, 0);

        Booking bookingRoomAt17 = bookingService.createBooking(1, "Maria", start1, end1);
        Booking bookingRoomAt12 = bookingService.createBooking(1, "Alex", start2, end2);
        Booking bookingRoomAt10 = bookingService.createBooking(1, "Lucas", start3, end3);

        // Act
        List<Booking> result = bookingService.findByRoomId(1);

        // Assert
        List<String> returnedBookingIds = result.stream()
                .map(booking -> booking.getUniqueId())
                .toList();

        Assertions.assertEquals(3, result.size());
        Assertions.assertEquals(bookingRoomAt10.getUniqueId(), returnedBookingIds.get(0));
        Assertions.assertEquals(bookingRoomAt12.getUniqueId(), returnedBookingIds.get(1));
        Assertions.assertEquals(bookingRoomAt17.getUniqueId(), returnedBookingIds.get(2));
    }

    @Test
    void shouldKeepStoredBookingsUnchangedWhenReturnedListIsModified() {
        // Arrange
        LocalDateTime start1 = today.atTime(10, 0);
        LocalDateTime end1 = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(12, 0);
        LocalDateTime end2 = today.atTime(13, 0);

        Booking bookingRoomA1 = bookingService.createBooking(1, "Lucas", start1, end1);
        Booking bookingRoomA2 = bookingService.createBooking(1, "Maria", start2, end2);
        Booking extraBooking = new Booking(1, "Alex", today.atTime(15, 0), today.atTime(16, 0));
        List<Booking> actualList = bookingService.findByRoomId(1);

        // Act & Assert
        Assertions.assertThrows(
                UnsupportedOperationException.class, () -> actualList.add(extraBooking)
        );

        List<Booking> afterAttempt = bookingService.findByRoomId(1);
        List<String> afterAttemptIds = afterAttempt.stream()
                .map(booking -> booking.getUniqueId())
                .toList();

        Assertions.assertEquals(2, afterAttempt.size());
        Assertions.assertEquals(bookingRoomA1.getUniqueId(), afterAttemptIds.get(0));
        Assertions.assertEquals(bookingRoomA2.getUniqueId(), afterAttemptIds.get(1));
    }

    @Test
    void shouldChangeStatusFromActiveToCancelled() {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

        Booking bookingRoom = bookingService.createBooking(1, "Maria", start, end);

        // Act
        Booking cancelled = bookingService.cancellationBooking(bookingRoom.getUniqueId());

        // Assert
        Assertions.assertEquals(BookingStatus.ACTIVE, bookingRoom.getBookingStatus());
        Assertions.assertEquals(BookingStatus.CANCELLED, cancelled.getBookingStatus());

        Optional<Booking> result = bookingService.searchById(bookingRoom.getUniqueId());
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(BookingStatus.CANCELLED, result.get().getBookingStatus());
    }
    @Test
    void shouldThrowWhenCancellingUnknownId(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

        bookingService.createBooking(1, "Maria", start, end);
        String unknownId = "unknown-id";

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class, () -> bookingService.cancellationBooking(unknownId)
        );
        Assertions.assertEquals("The uniqueId " + unknownId + " was not found, so the booking could not be cancelled.", exception.getMessage());
    }

    @Test
    void shouldBeIdempotentWhenCancellingTwice(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

        Booking bookingRoom = bookingService.createBooking(1, "Maria", start, end);

        String uniqueId = bookingRoom.getUniqueId();

        // Act
        bookingService.cancellationBooking(uniqueId);
        Booking secondCancelled = Assertions.assertDoesNotThrow(
                () -> bookingService.cancellationBooking(uniqueId)
        );

        // Assert
        Assertions.assertEquals(BookingStatus.CANCELLED, secondCancelled.getBookingStatus());

        Optional<Booking> result = bookingService.searchById(uniqueId);
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(BookingStatus.CANCELLED, result.get().getBookingStatus());
        Assertions.assertEquals(1, bookingService.getBookings().size());
    }

    @Test
    void shouldPreserveFieldsWhenCancelling(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
        Booking bookingRoom = bookingService.createBooking(3, "Lucas", start, end);
        String uniqueId = bookingRoom.getUniqueId();

        // Act
        Booking cancelled = bookingService.cancellationBooking(uniqueId);

        // Assert
        Optional<Booking> result = bookingService.searchById(uniqueId);
        Assertions.assertTrue(result.isPresent());
        Booking found = result.get();
        Assertions.assertEquals(uniqueId, found.getUniqueId());
        Assertions.assertEquals(3, found.getRoomId());
        Assertions.assertEquals("Lucas", found.getOrganizerName());
        Assertions.assertEquals(start, found.getStartTime());
        Assertions.assertEquals(end, found.getEndTime());
        Assertions.assertEquals(BookingStatus.CANCELLED, found.getBookingStatus());
        Assertions.assertEquals(BookingStatus.CANCELLED, cancelled.getBookingStatus());
    }

    @Test
    void shouldKeepCancelledBookingVisibleInLookup(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
        Booking bookingRoom = bookingService.createBooking(3, "Lucas", start, end);
        String uniqueId = bookingRoom.getUniqueId();

        // Act
        bookingService.cancellationBooking(uniqueId);

        // Assert
        Optional<Booking> result = bookingService.searchById(uniqueId);
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(BookingStatus.CANCELLED, result.get().getBookingStatus());
        Assertions.assertEquals(1, bookingService.getBookings().size());
    }

    @Test
    void shouldKeepCancelledBookingVisibleInRoomHistory(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(12, 0);
        LocalDateTime end2 = today.atTime(13, 0);

        Booking bookingRoom1A = bookingService.createBooking(1, "Maria", start, end);
        Booking bookingRoom1B = bookingService.createBooking(1, "Alex", start2, end2);
        Booking bookingRoom3 = bookingService.createBooking(3, "Lucas", start, end);

        // Act
        bookingService.cancellationBooking(bookingRoom1A.getUniqueId());

        // Assert
        List<Booking> roomHistory = bookingService.findByRoomId(1);

        List<String> roomHistoryIds = roomHistory.stream()
                .map(booking -> booking.getUniqueId())

                .toList();

        Optional<Booking> cancelledInHistory = roomHistory.stream()
                .filter(booking -> booking.getUniqueId().equals(bookingRoom1A.getUniqueId()))
                .findFirst();

        Assertions.assertEquals(2, roomHistory.size());
        Assertions.assertTrue(roomHistoryIds.contains(bookingRoom1A.getUniqueId()));
        Assertions.assertTrue(roomHistoryIds.contains(bookingRoom1B.getUniqueId()));
        Assertions.assertFalse(roomHistoryIds.contains(bookingRoom3.getUniqueId()));

        Assertions.assertTrue(cancelledInHistory.isPresent());
        Assertions.assertEquals(BookingStatus.CANCELLED, cancelledInHistory.get().getBookingStatus());
    }

    @Test
    void shouldNotAffectOtherBookingsWhenCancelling(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

        LocalDateTime start2 = today.atTime(12, 0);
        LocalDateTime end2 = today.atTime(13, 0);

        Booking bookingRoom1A = bookingService.createBooking(1, "Maria", start, end);
        Booking bookingRoom1B = bookingService.createBooking(1, "Alex", start2, end2);

        // Act
        bookingService.cancellationBooking(bookingRoom1A.getUniqueId());

        // Assert
        Optional<Booking> storedBooking1A = bookingService.searchById(bookingRoom1A.getUniqueId());
        Assertions.assertTrue(storedBooking1A.isPresent());
        Assertions.assertEquals(BookingStatus.CANCELLED, storedBooking1A.get().getBookingStatus());

        Optional<Booking> storedBooking1B = bookingService.searchById(bookingRoom1B.getUniqueId());
        Assertions.assertTrue(storedBooking1B.isPresent());
        Assertions.assertEquals(BookingStatus.ACTIVE, storedBooking1B.get().getBookingStatus());
    }

    @Test
    void shouldNotChangeStoredBookingWhenCancellingReturnedCopy(){
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);
        Booking bookingRoom = bookingService.createBooking(1, "Maria", start, end);

        // Act
        bookingRoom.cancel();

        // Assert
        Assertions.assertEquals(BookingStatus.CANCELLED, bookingRoom.getBookingStatus());

        Optional<Booking> storedBooking = bookingService.searchById(bookingRoom.getUniqueId());
        Assertions.assertTrue(storedBooking.isPresent());
        Assertions.assertEquals(BookingStatus.ACTIVE, storedBooking.get().getBookingStatus());
    }

    @Test
    void shouldAllowRebookingSameRoomAndIntervalAfterCancellation() {
        // Arrange
        LocalDateTime start = today.atTime(10, 0);
        LocalDateTime end = today.atTime(11, 0);

        Booking bookingRoom1A = bookingService.createBooking(1, "Lucas", start, end);

        // Act Assert
        // reject schedule overlaps
        IllegalStateException exception = Assertions.assertThrows(
                IllegalStateException.class, () -> bookingService.createBooking(
                        1, "Maria", start, end)
        );
        Assertions.assertEquals("The chosen room already has a scheduled time.", exception.getMessage());
        Assertions.assertEquals(1, bookingService.getBookings().size());

        // cancel the reservation that was stored
        bookingService.cancellationBooking(bookingRoom1A.getUniqueId());

        // Schedule an appointment again, following the cancellation.
        Booking reschedulingRoom = Assertions.assertDoesNotThrow(
                () -> bookingService.createBooking(
                        1, "Maria", start, end
                )
        );

        Optional<Booking> storedBooking = bookingService.searchById(reschedulingRoom.getUniqueId());
        Assertions.assertTrue(storedBooking.isPresent());
        Booking found = storedBooking.get();
        Assertions.assertEquals(BookingStatus.ACTIVE, found.getBookingStatus());
        Assertions.assertNotEquals(reschedulingRoom.getUniqueId(), bookingRoom1A.getUniqueId());
        Assertions.assertEquals(1, found.getRoomId());
        Assertions.assertEquals("Maria", found.getOrganizerName());
        Assertions.assertEquals(start, found.getStartTime());
        Assertions.assertEquals(end, found.getEndTime());
        Assertions.assertEquals(2, bookingService.getBookings().size());

        Optional<Booking> storedBooking1A = bookingService.searchById(bookingRoom1A.getUniqueId());
        Assertions.assertTrue(storedBooking1A.isPresent());
        Assertions.assertEquals(BookingStatus.CANCELLED, storedBooking1A.get().getBookingStatus());
    }
}
