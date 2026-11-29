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
    void setUp(){
        fixedClock = Clock.fixed(Instant.parse("2026-11-20T08:00:00Z"), ZoneId.of("America/Fortaleza"));
        bookingService = new BookingService(fixedClock);
    }

    @Test
    void shouldCreateBookingSuccessfully() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(fixedClock);
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);

        // Act
        Booking result = bookingService.createBooking(1, "Lucas",start, end);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertNotNull(result.getUniqueId());
        Assertions.assertEquals(1, result.getRoomId());
        Assertions.assertEquals("Lucas", result.getOrganizerName());
        Assertions.assertEquals(BookingStatus.ACTIVE, result.getBookingStatus());
        assertEquals(1, bookingService.getBookings().size());

    }
}
