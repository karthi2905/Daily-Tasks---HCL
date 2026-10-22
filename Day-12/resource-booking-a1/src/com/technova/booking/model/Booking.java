package com.technova.booking.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing an allocated booking reservation.
 * Includes interval overlap checking algorithm for conflict prevention.
 */
public class Booking extends BaseEntity<String> {

    private final String resourceId;
    private final String userId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final double totalCost;
    private BookingStatus status;

    public Booking(String id, String resourceId, String userId, LocalDateTime startTime,
                   LocalDateTime endTime, double totalCost, BookingStatus initialStatus) {
        super(id);
        this.resourceId = Objects.requireNonNull(resourceId, "Resource ID cannot be null");
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.startTime = Objects.requireNonNull(startTime, "Start time cannot be null");
        this.endTime = Objects.requireNonNull(endTime, "End time cannot be null");

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(String.format(
                    "Booking end time (%s) must be strictly after start time (%s)", endTime, startTime));
        }

        this.totalCost = totalCost;
        this.status = Objects.requireNonNull(initialStatus, "Initial status cannot be null");
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void confirm() {
        this.status = BookingStatus.CONFIRMED;
    }

    public void reject() {
        this.status = BookingStatus.REJECTED;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    /**
     * Checks if this active booking temporally overlaps with another requested interval [start, end).
     * Cancelled and Rejected bookings do not cause conflicts.
     *
     * @param requestedStart interval start (inclusive)
     * @param requestedEnd   interval end (exclusive)
     * @return true if an overlapping reservation conflict exists
     */
    public boolean overlapsWith(LocalDateTime requestedStart, LocalDateTime requestedEnd) {
        if (status == BookingStatus.CANCELLED || status == BookingStatus.REJECTED) {
            return false;
        }
        // Strict interval intersection: start < existingEnd AND end > existingStart
        return requestedStart.isBefore(this.endTime) && requestedEnd.isAfter(this.startTime);
    }

    @Override
    public String toString() {
        return String.format("Booking[id=%s, resource=%s, user=%s, slot=%s -> %s, status=%s, cost=%.2f]",
                getId(), resourceId, userId, startTime, endTime, status, totalCost);
    }
}
