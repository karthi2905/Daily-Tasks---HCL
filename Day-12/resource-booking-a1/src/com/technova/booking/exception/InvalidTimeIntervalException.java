package com.technova.booking.exception;

import java.time.LocalDateTime;

/**
 * Custom unchecked exception thrown when requested booking interval is chronologically invalid.
 */
public class InvalidTimeIntervalException extends RuntimeException {

    private final LocalDateTime start;
    private final LocalDateTime end;

    public InvalidTimeIntervalException(LocalDateTime start, LocalDateTime end, String reason) {
        super(String.format("Invalid booking interval (%s to %s): %s", start, end, reason));
        this.start = start;
        this.end = end;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}
