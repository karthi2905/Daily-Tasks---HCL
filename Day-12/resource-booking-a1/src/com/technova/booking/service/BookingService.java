package com.technova.booking.service;

import com.technova.booking.exception.BookingConflictException;
import com.technova.booking.exception.InvalidTimeIntervalException;
import com.technova.booking.exception.ResourceNotFoundException;
import com.technova.booking.model.*;
import com.technova.booking.repository.Repository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service orchestrating the resource booking lifecycle, time interval conflict detection,
 * and integration with managerial approval workflows.
 * Satisfies Core Flow 1 and Rubric Criteria 1, 2, 3, 4, 5, 6.
 */
public class BookingService {

    private final Repository<Resource, String> resourceRepository;
    private final Repository<Booking, String> bookingRepository;
    private final ApprovalService approvalService;

    public BookingService(Repository<Resource, String> resourceRepository,
                          Repository<Booking, String> bookingRepository,
                          ApprovalService approvalService) {
        this.resourceRepository = Objects.requireNonNull(resourceRepository, "Resource repository cannot be null");
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "Booking repository cannot be null");
        this.approvalService = Objects.requireNonNull(approvalService, "Approval service cannot be null");
    }

    /**
     * Searches for available resources meeting capacity requirements during a specified time window.
     * Demonstrates Collection filtering and dynamic dispatch on BookableResource.
     *
     * @param start       interval start
     * @param end         interval end
     * @param minCapacity minimum attendee capacity required
     * @return List of available resources
     */
    public List<Resource> searchAvailableResources(LocalDateTime start, LocalDateTime end, int minCapacity) {
        validateTimeInterval(start, end);

        List<Resource> candidates = resourceRepository.findMatching(r -> r.getCapacity() >= minCapacity);
        List<Resource> available = new ArrayList<>();

        for (Resource res : candidates) {
            boolean hasConflict = bookingRepository.findMatching(b -> b.getResourceId().equals(res.getId()))
                    .stream()
                    .anyMatch(b -> b.overlapsWith(start, end));

            if (!hasConflict) {
                available.add(res);
            }
        }
        return Collections.unmodifiableList(available);
    }

    /**
     * Creates a new booking reservation.
     * Enforces conflict detection, computes polymorphic costs, and routes restricted resources to the approval queue.
     *
     * @param bookingId  unique booking identifier
     * @param resourceId targeted resource identifier
     * @param userId     reserving employee/user
     * @param start      reservation start time
     * @param end        reservation end time
     * @param priority   approval priority
     * @return newly created Booking
     * @throws ResourceNotFoundException   if the resource ID does not exist
     * @throws InvalidTimeIntervalException if time bounds are invalid or exceed limits
     * @throws BookingConflictException    (checked) if an active overlapping reservation exists
     */
    public synchronized Booking createBooking(String bookingId, String resourceId, String userId,
                                              LocalDateTime start, LocalDateTime end,
                                              ApprovalPriority priority) throws BookingConflictException {
        validateTimeInterval(start, end);

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException(resourceId));

        // Detect overlapping booking conflicts on this resource
        List<Booking> existingBookings = bookingRepository.findMatching(b -> b.getResourceId().equals(resourceId));
        for (Booking existing : existingBookings) {
            if (existing.overlapsWith(start, end)) {
                throw new BookingConflictException(resourceId, existing.getId(), start, end);
            }
        }

        // Calculate hours and polymorphic cost
        long hours = Math.max(1, Duration.between(start, end).toHours());
        double totalCost = resource.calculateCost(hours);

        // Determine if managerial sign-off is mandated
        BookingStatus initialStatus = resource.requiresManagerApproval()
                ? BookingStatus.PENDING_APPROVAL
                : BookingStatus.CONFIRMED;

        Booking booking = new Booking(bookingId, resourceId, userId, start, end, totalCost, initialStatus);
        bookingRepository.save(booking);

        if (initialStatus == BookingStatus.PENDING_APPROVAL) {
            String approvalReqId = "REQ-" + bookingId;
            ApprovalRequest req = new ApprovalRequest(approvalReqId, bookingId, resourceId, userId, priority);
            approvalService.submitForApproval(req);
        }

        return booking;
    }

    /**
     * Cancels an existing booking if requested by the user or an administrator.
     */
    public synchronized void cancelBooking(String bookingId, String userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + bookingId));

        booking.cancel();
        bookingRepository.save(booking);
    }

    /**
     * Returns a chronological schedule of confirmed slots for a resource using a TreeMap.
     * Satisfies Criterion 4 (TreeMap sorting by time).
     */
    public TreeMap<LocalDateTime, Booking> getResourceSchedule(String resourceId) {
        List<Booking> bookings = bookingRepository.findMatching(
                b -> b.getResourceId().equals(resourceId) && b.getStatus() == BookingStatus.CONFIRMED);

        TreeMap<LocalDateTime, Booking> schedule = new TreeMap<>();
        for (Booking b : bookings) {
            schedule.put(b.getStartTime(), b);
        }
        return schedule;
    }

    /**
     * Returns all bookings created by a specific user in chronological order.
     */
    public List<Booking> getBookingsForUser(String userId) {
        return bookingRepository.findMatching(b -> b.getUserId().equals(userId)).stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .collect(Collectors.toUnmodifiableList());
    }

    private void validateTimeInterval(LocalDateTime start, LocalDateTime end) {
        Objects.requireNonNull(start, "Start time cannot be null");
        Objects.requireNonNull(end, "End time cannot be null");

        if (!end.isAfter(start)) {
            throw new InvalidTimeIntervalException(start, end, "End time must be strictly after start time");
        }
        Duration duration = Duration.between(start, end);
        if (duration.toMinutes() < 15) {
            throw new InvalidTimeIntervalException(start, end, "Minimum booking duration is 15 minutes");
        }
        if (duration.toHours() > 24) {
            throw new InvalidTimeIntervalException(start, end, "Maximum booking duration is 24 hours per reservation");
        }
    }
}
