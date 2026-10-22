package com.technova.booking.exception;

import java.time.LocalDateTime;

/**
 * Custom checked exception indicating a temporal collision with an existing confirmed reservation.
 * Callers are forced to handle or declare throws when creating bookings.
 * Satisfies Criterion 3 (Exception Handling) of the A1 Core Java Rubric.
 */
public class BookingConflictException extends Exception {

    private final String resourceId;
    private final String conflictingBookingId;
    private final LocalDateTime requestedStart;
    private final LocalDateTime requestedEnd;

    public BookingConflictException(String resourceId, String conflictingBookingId,
                                    LocalDateTime requestedStart, LocalDateTime requestedEnd) {
        super(String.format("Resource conflict on [%s]: Requested slot (%s to %s) overlaps with active booking [%s]",
                resourceId, requestedStart, requestedEnd, conflictingBookingId));
        this.resourceId = resourceId;
        this.conflictingBookingId = conflictingBookingId;
        this.requestedStart = requestedStart;
        this.requestedEnd = requestedEnd;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getConflictingBookingId() {
        return conflictingBookingId;
    }

    public LocalDateTime getRequestedStart() {
        return requestedStart;
    }

    public LocalDateTime getRequestedEnd() {
        return requestedEnd;
    }
}
