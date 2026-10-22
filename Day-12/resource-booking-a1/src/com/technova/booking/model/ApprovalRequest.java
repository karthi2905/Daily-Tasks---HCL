package com.technova.booking.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing an approval request placed in the manager queue.
 * Implements Comparable to prioritize URGENT/HIGH priority requests, with FIFO timestamp tie-breaking.
 */
public class ApprovalRequest extends BaseEntity<String> implements Comparable<ApprovalRequest> {

    private final String bookingId;
    private final String resourceId;
    private final String userId;
    private final ApprovalPriority priority;
    private final LocalDateTime submittedAt;

    public ApprovalRequest(String id, String bookingId, String resourceId, String userId, ApprovalPriority priority) {
        super(id);
        this.bookingId = Objects.requireNonNull(bookingId, "Booking ID cannot be null");
        this.resourceId = Objects.requireNonNull(resourceId, "Resource ID cannot be null");
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.priority = Objects.requireNonNull(priority, "Priority cannot be null");
        this.submittedAt = LocalDateTime.now();
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getUserId() {
        return userId;
    }

    public ApprovalPriority getPriority() {
        return priority;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    @Override
    public int compareTo(ApprovalRequest other) {
        // Higher weight priority comes first (descending)
        int priorityComparison = Integer.compare(other.priority.getWeight(), this.priority.getWeight());
        if (priorityComparison != 0) {
            return priorityComparison;
        }
        // If priorities match, earlier submission comes first (FIFO ascending)
        return this.submittedAt.compareTo(other.submittedAt);
    }

    @Override
    public String toString() {
        return String.format("ApprovalRequest[id=%s, booking=%s, resource=%s, user=%s, priority=%s]",
                getId(), bookingId, resourceId, userId, priority);
    }
}
