package com.technova.booking.exception;

import com.technova.booking.model.UserRole;

/**
 * Custom unchecked exception thrown when an actor lacks sufficient privileges to approve or reject a booking.
 */
public class UnauthorizedApprovalException extends RuntimeException {

    private final String userId;
    private final UserRole currentRole;

    public UnauthorizedApprovalException(String userId, UserRole currentRole) {
        super(String.format("User [%s] with role [%s] is unauthorized to approve or reject restricted bookings",
                userId, currentRole));
        this.userId = userId;
        this.currentRole = currentRole;
    }

    public String getUserId() {
        return userId;
    }

    public UserRole getCurrentRole() {
        return currentRole;
    }
}
