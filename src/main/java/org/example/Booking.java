package org.example;

import java.time.LocalDateTime;
import java.util.UUID;

public class Booking {

    private final String uniqueId = UUID.randomUUID().toString();
    private final int roomId;
    private final String organizerName;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private BookingStatus bookingStatus = BookingStatus.ACTIVE;

    public Booking(int roomId, String organizerName, LocalDateTime startTime, LocalDateTime endTime) {
        this.roomId = roomId;
        this.organizerName = organizerName;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getUniqueId() {
        return uniqueId;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void cancel() {
        this.bookingStatus = BookingStatus.CANCELLED;
    }
}
