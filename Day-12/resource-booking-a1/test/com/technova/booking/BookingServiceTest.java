package com.technova.booking;

import com.technova.booking.exception.BookingConflictException;
import com.technova.booking.exception.InvalidTimeIntervalException;
import com.technova.booking.exception.ResourceNotFoundException;
import com.technova.booking.exception.UnauthorizedApprovalException;
import com.technova.booking.model.*;
import com.technova.booking.repository.InMemoryRepository;
import com.technova.booking.repository.Repository;
import com.technova.booking.service.ApprovalService;
import com.technova.booking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 12 — A1 Core Java Practical (BookMg Core Flows & Rubric Verification)")
class BookingServiceTest {

    private Repository<Resource, String> resourceRepo;
    private Repository<Booking, String> bookingRepo;
    private Repository<User, String> userRepo;
    private ApprovalService approvalService;
    private BookingService bookingService;

    private LocalDateTime baseTime;
    private User employee;
    private User manager;

    @BeforeEach
    void setUp() {
        resourceRepo = new InMemoryRepository<>();
        bookingRepo = new InMemoryRepository<>();
        userRepo = new InMemoryRepository<>();
        approvalService = new ApprovalService(bookingRepo);
        bookingService = new BookingService(resourceRepo, bookingRepo, approvalService);

        baseTime = LocalDateTime.now().plusDays(2).withHour(9).withMinute(0).withSecond(0).withNano(0);

        employee = new User("U-01", "Aarav Sharma", "aarav@technova.com", "Engineering", UserRole.EMPLOYEE);
        manager = new User("U-02", "Priya Nair", "priya@technova.com", "Operations", UserRole.MANAGER);
        userRepo.save(employee);
        userRepo.save(manager);

        MeetingRoom conf = new MeetingRoom(
                "MR-101", "Conference Alpha", "Floor 1", 12, 50.0,
                Set.of("Projector", "Wifi"), RoomType.CONFERENCE_ROOM, true, true);

        MeetingRoom board = new MeetingRoom(
                "MR-201", "Executive Boardroom", "Floor 3", 25, 200.0,
                Set.of("Displays", "Telepresence"), RoomType.EXECUTIVE_BOARDROOM, true, true);

        LabFacility cleanroom = new LabFacility(
                "LAB-01", "Cleanroom Lab", "Basement B1", 6, 100.0,
                Set.of("HEPA-Filter", "Glovebox"), 8, "ISO-5", true);

        resourceRepo.save(conf);
        resourceRepo.save(board);
        resourceRepo.save(cleanroom);
    }

    @Test
    @DisplayName("Flow 1: Successfully create booking for standard meeting room")
    void testCreateBookingSuccess() throws BookingConflictException {
        Booking booking = bookingService.createBooking(
                "B-1", "MR-101", employee.getId(), baseTime, baseTime.plusHours(2), ApprovalPriority.NORMAL);

        assertNotNull(booking);
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(100.0, booking.getTotalCost(), 0.001); // 50 * 2 hrs
    }

    @Test
    @DisplayName("Flow 1: Overlapping booking request throws checked BookingConflictException")
    void testBookingOverlapConflictPrevention() throws BookingConflictException {
        // Book 09:00 -> 11:00
        bookingService.createBooking(
                "B-1", "MR-101", employee.getId(), baseTime, baseTime.plusHours(2), ApprovalPriority.NORMAL);

        // Attempt overlap 10:00 -> 12:00
        BookingConflictException ex = assertThrows(BookingConflictException.class, () ->
                bookingService.createBooking("B-2", "MR-101", employee.getId(),
                        baseTime.plusHours(1), baseTime.plusHours(3), ApprovalPriority.NORMAL));

        assertEquals("MR-101", ex.getResourceId());
        assertEquals("B-1", ex.getConflictingBookingId());
    }

    @Test
    @DisplayName("Flow 1: Non-overlapping consecutive booking succeeds")
    void testNonOverlappingConsecutiveBooking() throws BookingConflictException {
        // Book 09:00 -> 11:00
        bookingService.createBooking(
                "B-1", "MR-101", employee.getId(), baseTime, baseTime.plusHours(2), ApprovalPriority.NORMAL);

        // Immediately following slot 11:00 -> 12:00
        Booking b2 = bookingService.createBooking(
                "B-2", "MR-101", employee.getId(), baseTime.plusHours(2), baseTime.plusHours(3), ApprovalPriority.NORMAL);

        assertEquals(BookingStatus.CONFIRMED, b2.getStatus());
    }

    @Test
    @DisplayName("Flow 1: Unknown resource ID throws unchecked ResourceNotFoundException")
    void testUnknownResourceThrowsException() {
        assertThrows(ResourceNotFoundException.class, () ->
                bookingService.createBooking("B-X", "MR-999", employee.getId(),
                        baseTime, baseTime.plusHours(1), ApprovalPriority.NORMAL));
    }

    @Test
    @DisplayName("Flow 1: Invalid time interval (end before start) throws InvalidTimeIntervalException")
    void testInvalidTimeIntervalThrowsException() {
        assertThrows(InvalidTimeIntervalException.class, () ->
                bookingService.createBooking("B-X", "MR-101", employee.getId(),
                        baseTime.plusHours(2), baseTime, ApprovalPriority.NORMAL));
    }

    @Test
    @DisplayName("Flow 1: TreeMap returns chronological schedule of confirmed bookings")
    void testTreeMapResourceSchedule() throws BookingConflictException {
        bookingService.createBooking(
                "B-2", "MR-101", employee.getId(), baseTime.plusHours(3), baseTime.plusHours(4), ApprovalPriority.NORMAL);
        bookingService.createBooking(
                "B-1", "MR-101", employee.getId(), baseTime, baseTime.plusHours(1), ApprovalPriority.NORMAL);

        TreeMap<LocalDateTime, Booking> schedule = bookingService.getResourceSchedule("MR-101");
        assertEquals(2, schedule.size());
        assertEquals("B-1", schedule.firstEntry().getValue().getId(), "Earliest booking must be first in TreeMap");
        assertEquals("B-2", schedule.lastEntry().getValue().getId(), "Latest booking must be last in TreeMap");
    }

    @Test
    @DisplayName("Flow 2: Restricted Lab requires manager approval and initializes PENDING_APPROVAL")
    void testRestrictedResourceInitialStatus() throws BookingConflictException {
        Booking labBooking = bookingService.createBooking(
                "B-LAB", "LAB-01", employee.getId(), baseTime, baseTime.plusHours(3), ApprovalPriority.HIGH);

        assertEquals(BookingStatus.PENDING_APPROVAL, labBooking.getStatus());
        assertEquals(1, approvalService.getPendingCount());
        assertEquals(325.0, labBooking.getTotalCost(), 0.001); // 100*3 + 25 safety fee
    }

    @Test
    @DisplayName("Flow 2: PriorityQueue correctly prioritizes URGENT requests ahead of HIGH requests")
    void testApprovalPriorityQueueOrdering() throws BookingConflictException {
        bookingService.createBooking("B-HIGH", "LAB-01", employee.getId(),
                baseTime, baseTime.plusHours(1), ApprovalPriority.HIGH);
        bookingService.createBooking("B-URGENT", "MR-201", employee.getId(),
                baseTime.plusDays(1), baseTime.plusDays(1).plusHours(2), ApprovalPriority.URGENT);

        assertEquals(2, approvalService.getPendingCount());
        ApprovalRequest next = approvalService.peekNext().orElseThrow();
        assertEquals("B-URGENT", next.getBookingId(), "PriorityQueue must deliver URGENT priority first");
    }

    @Test
    @DisplayName("Flow 2: Unauthorized employee approval attempt throws UnauthorizedApprovalException")
    void testUnauthorizedApprovalThrowsException() throws BookingConflictException {
        bookingService.createBooking("B-LAB", "LAB-01", employee.getId(),
                baseTime, baseTime.plusHours(2), ApprovalPriority.NORMAL);

        assertThrows(UnauthorizedApprovalException.class, () ->
                approvalService.approveNext(employee));
    }

    @Test
    @DisplayName("Flow 2: Manager approval transitions booking status to CONFIRMED")
    void testManagerApprovalSuccess() throws BookingConflictException {
        bookingService.createBooking("B-LAB", "LAB-01", employee.getId(),
                baseTime, baseTime.plusHours(2), ApprovalPriority.NORMAL);

        ApprovalRequest approved = approvalService.approveNext(manager);
        Booking booking = bookingRepo.findById(approved.getBookingId()).orElseThrow();

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(0, approvalService.getPendingCount());
    }

    @Test
    @DisplayName("Flow 2: Manager rejection transitions booking status to REJECTED")
    void testManagerRejectionSuccess() throws BookingConflictException {
        bookingService.createBooking("B-LAB", "LAB-01", employee.getId(),
                baseTime, baseTime.plusHours(2), ApprovalPriority.NORMAL);

        ApprovalRequest rejected = approvalService.rejectNext(manager, "Safety maintenance in progress");
        Booking booking = bookingRepo.findById(rejected.getBookingId()).orElseThrow();

        assertEquals(BookingStatus.REJECTED, booking.getStatus());
        assertEquals(0, approvalService.getPendingCount());
    }

    @Test
    @DisplayName("Polymorphism: Boardroom applies 15% executive surcharge")
    void testPolymorphicPricingCalculation() {
        Resource conf = resourceRepo.findById("MR-101").orElseThrow();
        Resource board = resourceRepo.findById("MR-201").orElseThrow();
        Resource lab = resourceRepo.findById("LAB-01").orElseThrow();

        assertEquals(100.0, conf.calculateCost(2), 0.001); // 50 * 2
        assertEquals(460.0, board.calculateCost(2), 0.001); // (200 * 2) * 1.15
        assertEquals(225.0, lab.calculateCost(2), 0.001); // (100 * 2) + 25
    }

    @Test
    @DisplayName("Generics: Repository saveAll and findMatching with bounded wildcards")
    void testGenericRepositoryBoundedWildcards() {
        List<MeetingRoom> rooms = List.of(
                new MeetingRoom("MR-301", "Mini 1", "F1", 4, 20.0, Set.of("Wifi"), RoomType.HUDDLE_ROOM, false, true),
                new MeetingRoom("MR-302", "Mini 2", "F1", 4, 20.0, Set.of("Wifi"), RoomType.HUDDLE_ROOM, false, true)
        );
        resourceRepo.saveAll(rooms); // accepts Collection<? extends Resource>

        List<Resource> found = resourceRepo.findMatching(r -> r.getCapacity() == 4);
        assertEquals(2, found.size());
    }
}
