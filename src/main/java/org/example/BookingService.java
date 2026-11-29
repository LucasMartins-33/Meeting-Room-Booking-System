package org.example;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;

public class BookingService {

    private final List<Booking> bookings = new ArrayList<>();
    private final Clock clock;
    private RoomService roomService;

    public BookingService(Clock clock, RoomService roomService) {
        this.clock = clock;
        this.roomService = roomService;
    }

    public Booking createBooking(int roomId, String organizerName, LocalDateTime start, LocalDateTime end) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end times are required.");
        }

        if (!roomService.existsById(roomId)) {
            throw new IllegalArgumentException("Invalid room ID value! Please enter a valid ID.");
        }

        if (organizerName == null || organizerName.isBlank()) {
            throw new IllegalArgumentException("The name cannot be left empty");
        }

        if (start.isBefore(now)) {
            throw new IllegalArgumentException(("Booking start time cannot be in the past"));
        }

        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Booking start time must be strictly before end time");
        }

        for (Booking existing : bookings) {
            if (existing.getRoomId() == roomId && existing.getBookingStatus() == BookingStatus.ACTIVE && start.isBefore(existing.getEndTime()) && end.isAfter(existing.getStartTime())) {
                throw new IllegalStateException("The chosen room already has a scheduled time.");
            }
        }

        Booking booking = new Booking(roomId, organizerName, start, end);
        Booking copyBooking = new Booking(booking);
        bookings.add(booking);
        return copyBooking;
    }

    public List<Booking> getBookings() {
        return bookings.stream()
                .map(booking -> new Booking(booking))
                .toList();
    }

    private Optional<Booking> searchOriginalById(String uniqueId){
        return bookings.stream()
                .filter(booking -> booking.getUniqueId().equals(uniqueId))
                .findFirst();
    }

    public Optional<Booking> searchById(String uniqueId) {
        return bookings.stream()
                .filter(booking -> booking.getUniqueId().equals(uniqueId))
                .map(booking -> new Booking(booking))
                .findFirst();
    }

    public List<Booking> findByRoomId(int roomId) {
        if (!roomService.existsById(roomId)){
            throw new IllegalArgumentException("The room ID was not found.");
        }
        return bookings.stream().filter(booking -> booking.getRoomId() == roomId)
                .map(booking -> new Booking(booking))
                .sorted(Comparator.comparing(Booking :: getStartTime)
                        .thenComparing(Booking :: getUniqueId))
                .toList();
    }

    public Booking cancellationBooking(String uniqueId) {

        if (searchOriginalById(uniqueId).isEmpty()) {
            throw new IllegalArgumentException("The uniqueId " + uniqueId + " was not found, so the booking could not be cancelled.");
        }

        Booking result = searchById(uniqueId).get();
        result.cancel();

        Booking original = searchOriginalById(uniqueId).get();
        original.cancel();
        return new Booking(original);
    }
}

