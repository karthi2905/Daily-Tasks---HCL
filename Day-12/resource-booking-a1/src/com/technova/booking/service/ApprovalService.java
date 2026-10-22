package com.technova.booking.service;

import com.technova.booking.exception.UnauthorizedApprovalException;
import com.technova.booking.model.*;
import com.technova.booking.repository.Repository;

import java.util.*;

/**
 * Service managing the restricted-resource approval workflow via a PriorityQueue.
 * Satisfies Core Flow 2 and Criterion 4 (Collections - Queue).
 */
public class ApprovalService {

    private final Queue<ApprovalRequest> approvalQueue;
    private final Repository<Booking, String> bookingRepository;

    public ApprovalService(Repository<Booking, String> bookingRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "Booking repository cannot be null");
        this.approvalQueue = new PriorityQueue<>(); // Natural order via Comparable<ApprovalRequest>
    }

    /**
     * Enqueues a restricted booking for managerial review.
     */
    public synchronized void submitForApproval(ApprovalRequest request) {
        Objects.requireNonNull(request, "Approval request cannot be null");
        approvalQueue.offer(request);
    }

    /**
     * Returns the number of requests currently pending approval.
     */
    public synchronized int getPendingCount() {
        return approvalQueue.size();
    }

    /**
     * Peeks at the next highest-priority approval request without removing it.
     */
    public synchronized Optional<ApprovalRequest> peekNext() {
        return Optional.ofNullable(approvalQueue.peek());
    }

    /**
     * Approves the highest-priority pending request in the queue.
     * Enforces role authorization (requires MANAGER or ADMIN).
     *
     * @param approver authorized user performing the review
     * @return the approved request
     * @throws UnauthorizedApprovalException if the approver is not a MANAGER or ADMIN
     * @throws NoSuchElementException        if the approval queue is empty
     */
    public synchronized ApprovalRequest approveNext(User approver) {
        verifyApproverRole(approver);
        ApprovalRequest request = approvalQueue.poll();
        if (request == null) {
            throw new NoSuchElementException("No approval requests currently pending in queue");
        }

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new IllegalStateException("Booking missing for approval request: " + request.getBookingId()));

        booking.confirm();
        bookingRepository.save(booking);
        return request;
    }

    /**
     * Rejects the highest-priority pending request in the queue.
     *
     * @param approver authorized user performing the review
     * @param reason   justification for rejection
     * @return the rejected request
     */
    public synchronized ApprovalRequest rejectNext(User approver, String reason) {
        verifyApproverRole(approver);
        ApprovalRequest request = approvalQueue.poll();
        if (request == null) {
            throw new NoSuchElementException("No approval requests currently pending in queue");
        }

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new IllegalStateException("Booking missing for approval request: " + request.getBookingId()));

        booking.reject();
        bookingRepository.save(booking);
        return request;
    }

    /**
     * Returns a safe snapshot list of all currently queued requests.
     */
    public synchronized List<ApprovalRequest> getQueuedRequestsSnapshot() {
        List<ApprovalRequest> snapshot = new ArrayList<>(approvalQueue);
        Collections.sort(snapshot); // Sorted by priority
        return Collections.unmodifiableList(snapshot);
    }

    private void verifyApproverRole(User approver) {
        Objects.requireNonNull(approver, "Approver cannot be null");
        if (approver.getRole() != UserRole.MANAGER && approver.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedApprovalException(approver.getId(), approver.getRole());
        }
    }
}
