package org.example;

import java.time.LocalDateTime;
import java.util.UUID;

public class Booking {

    private final String uniqueId;
    private final int roomId;
    private final String organizerName;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private BookingStatus bookingStatus;

    public Booking(int roomId, String organizerName, LocalDateTime startTime, LocalDateTime endTime) {
        this.uniqueId = UUID.randomUUID().toString();
        this.roomId = roomId;
        this.organizerName = organizerName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.bookingStatus = BookingStatus.ACTIVE;
    }

    Booking(Booking originalBooking) {
        this.uniqueId = originalBooking.uniqueId;
        this.roomId = originalBooking.roomId;
        this.organizerName = originalBooking.organizerName;
        this.startTime = originalBooking.startTime;
        this.endTime = originalBooking.endTime;
        this.bookingStatus = originalBooking.bookingStatus;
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
