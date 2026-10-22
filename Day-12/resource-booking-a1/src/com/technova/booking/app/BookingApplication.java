package com.technova.booking.app;

import com.technova.booking.exception.BookingConflictException;
import com.technova.booking.exception.InvalidTimeIntervalException;
import com.technova.booking.exception.ResourceNotFoundException;
import com.technova.booking.exception.UnauthorizedApprovalException;
import com.technova.booking.model.*;
import com.technova.booking.repository.InMemoryRepository;
import com.technova.booking.repository.Repository;
import com.technova.booking.service.ApprovalService;
import com.technova.booking.service.BookingService;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Main console application demonstrating the A1 Core Java Practical assessment.
 * Demonstrates the 2 core flows, custom exceptions, class hierarchy, and collection usages.
 */
public class BookingApplication {

    private final Repository<Resource, String> resourceRepo = new InMemoryRepository<>();
    private final Repository<Booking, String> bookingRepo = new InMemoryRepository<>();
    private final Repository<User, String> userRepo = new InMemoryRepository<>();
    private final ApprovalService approvalService = new ApprovalService(bookingRepo);
    private final BookingService bookingService = new BookingService(resourceRepo, bookingRepo, approvalService);

    public static void main(String[] args) {
        BookingApplication app = new BookingApplication();
        app.seedData();

        if (args.length > 0 && args[0].equalsIgnoreCase("--interactive")) {
            app.runInteractiveMenu();
        } else {
            app.runAutomatedDemonstration();
        }
    }

    public void seedData() {
        // Meeting Rooms (Hierarchy & Sets for Amenities)
        Set<String> huddleAmenities = new HashSet<>(Arrays.asList("Whiteboard", "HighSpeedWifi"));
        MeetingRoom huddle = new MeetingRoom(
                "MR-101", "Apollo Huddle", "Floor 1, West Wing", 6, 30.0,
                huddleAmenities, RoomType.HUDDLE_ROOM, false, true);

        Set<String> confAmenities = new HashSet<>(Arrays.asList("4K Projector", "Polycom Conference Phone", "Whiteboard"));
        MeetingRoom confRoom = new MeetingRoom(
                "MR-201", "Titan Conference Hall", "Floor 2, Central", 18, 75.0,
                confAmenities, RoomType.CONFERENCE_ROOM, true, true);

        Set<String> boardAmenities = new HashSet<>(Arrays.asList("Dual 85-inch Displays", "Executive Telepresence", "Catering Bar"));
        MeetingRoom boardroom = new MeetingRoom(
                "MR-301", "Olympus Executive Boardroom", "Floor 3, Penthouse", 24, 180.0,
                boardAmenities, RoomType.EXECUTIVE_BOARDROOM, true, true);

        // Lab Facilities (Restricted Access)
        Set<String> labAmenities = new HashSet<>(Arrays.asList("Oscilloscope", "Cleanroom Air Filtration", "Logic Analyzer"));
        LabFacility photonicsLab = new LabFacility(
                "LAB-01", "Quantum Photonics Lab", "Basement B2, Secure Area", 8, 120.0,
                labAmenities, 10, "ISO-14644-Class-5", true);

        resourceRepo.save(huddle);
        resourceRepo.save(confRoom);
        resourceRepo.save(boardroom);
        resourceRepo.save(photonicsLab);

        // Users
        userRepo.save(new User("U-01", "Aarav Sharma", "aarav@technova.com", "Engineering", UserRole.EMPLOYEE));
        userRepo.save(new User("U-02", "Priya Nair", "priya@technova.com", "Operations", UserRole.MANAGER));
        userRepo.save(new User("U-03", "Karthik Raja", "karthik@technova.com", "Executive Leadership", UserRole.ADMIN));
    }

    public void runAutomatedDemonstration() {
        System.out.println("================================================================================");
        System.out.println("   TechNova Meeting Room & Resource Booking System (BookMg) — A1 Assessment     ");
        System.out.println("================================================================================");

        LocalDateTime baseTime = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);

        // -------------------------------------------------------------------------
        // CORE FLOW 1: Resource Search & Booking Creation with Interval Conflict Prevention
        // -------------------------------------------------------------------------
        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.println(" [CORE FLOW 1] Resource Search, Booking Creation & Interval Conflict Prevention");
        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("1. Searching for available resources with capacity >= 10 for slot 10:00 -> 12:00...");
        List<Resource> available = bookingService.searchAvailableResources(baseTime, baseTime.plusHours(2), 10);
        for (Resource r : available) {
            System.out.printf("   - %s: %s (Cap: %d, Rate: $%.2f/hr, Amenities: %s)%n",
                    r.getId(), r.getName(), r.getCapacity(), r.getHourlyRate(), r.getAmenities());
        }

        System.out.println("\n2. Booking 'MR-201' (Titan Conference Hall) for Aarav (Employee) from 10:00 to 12:00...");
        try {
            Booking b1 = bookingService.createBooking(
                    "BKG-1001", "MR-201", "U-01", baseTime, baseTime.plusHours(2), ApprovalPriority.NORMAL);
            System.out.println("   [SUCCESS] Booking Created: " + b1);
            System.out.printf("   Status: %s, Polymorphic Total Cost: $%.2f%n", b1.getStatus(), b1.getTotalCost());
        } catch (BookingConflictException e) {
            System.err.println("   [UNEXPECTED CONFLICT]: " + e.getMessage());
        }

        System.out.println("\n3. Attempting OVERLAPPING Booking on 'MR-201' from 11:00 to 13:00 (Should be rejected)...");
        try {
            bookingService.createBooking(
                    "BKG-1002", "MR-201", "U-01", baseTime.plusHours(1), baseTime.plusHours(3), ApprovalPriority.NORMAL);
            System.err.println("   [ERROR] Conflict check failed to prevent overlap!");
        } catch (BookingConflictException e) {
            System.out.println("   [EXPECTED CHECKED EXCEPTION CAUGHT]:");
            System.out.println("   -> " + e.getMessage());
            System.out.println("   -> Conflicting Booking ID: " + e.getConflictingBookingId());
        }

        System.out.println("\n4. Attempting Booking on Unknown Resource 'MR-999' (Unchecked Exception)...");
        try {
            bookingService.createBooking(
                    "BKG-1003", "MR-999", "U-01", baseTime, baseTime.plusHours(1), ApprovalPriority.NORMAL);
        } catch (ResourceNotFoundException e) {
            System.out.println("   [EXPECTED UNCHECKED EXCEPTION CAUGHT]: " + e.getMessage());
        } catch (BookingConflictException e) {
            System.err.println("   [CONFLICT]: " + e.getMessage());
        }

        System.out.println("\n5. Attempting Booking with Invalid Interval (end before start)...");
        try {
            bookingService.createBooking(
                    "BKG-1004", "MR-101", "U-01", baseTime.plusHours(2), baseTime, ApprovalPriority.NORMAL);
        } catch (InvalidTimeIntervalException e) {
            System.out.println("   [EXPECTED UNCHECKED EXCEPTION CAUGHT]: " + e.getMessage());
        } catch (BookingConflictException e) {
            // unreachable
        }

        System.out.println("\n6. Inspecting Chronological Confirmed Resource Schedule (TreeMap)...");
        TreeMap<LocalDateTime, Booking> schedule = bookingService.getResourceSchedule("MR-201");
        schedule.forEach((time, bkg) ->
                System.out.printf("   Slot: %s | Confirmed ID: %s | User: %s%n", time, bkg.getId(), bkg.getUserId()));

        // -------------------------------------------------------------------------
        // CORE FLOW 2: Restricted Resource Booking & Manager Approval Queue
        // -------------------------------------------------------------------------
        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.println(" [CORE FLOW 2] Restricted Resource Booking & Priority Approval Queue Workflow");
        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("1. Aarav (Employee) requests Restricted Quantum Photonics Lab (LAB-01) with HIGH priority...");
        try {
            Booking labBooking = bookingService.createBooking(
                    "BKG-2001", "LAB-01", "U-01", baseTime.plusDays(1), baseTime.plusDays(1).plusHours(4), ApprovalPriority.HIGH);
            System.out.println("   [SUCCESS] Booking Created: " + labBooking);
            System.out.println("   Initial Status: " + labBooking.getStatus() + " (Waiting in Approval Queue)");
        } catch (BookingConflictException e) {
            System.err.println("   [CONFLICT]: " + e.getMessage());
        }

        System.out.println("\n2. Aarav requests Executive Boardroom (MR-301) with URGENT priority...");
        try {
            Booking boardBooking = bookingService.createBooking(
                    "BKG-2002", "MR-301", "U-01", baseTime.plusDays(2), baseTime.plusDays(2).plusHours(3), ApprovalPriority.URGENT);
            System.out.println("   [SUCCESS] Booking Created: " + boardBooking);
            System.out.println("   Initial Status: " + boardBooking.getStatus() + " (Waiting in Approval Queue)");
        } catch (BookingConflictException e) {
            System.err.println("   [CONFLICT]: " + e.getMessage());
        }

        System.out.println("\n3. Inspecting Pending Requests in Manager PriorityQueue (Urgent must precede High)...");
        List<ApprovalRequest> pending = approvalService.getQueuedRequestsSnapshot();
        for (int i = 0; i < pending.size(); i++) {
            ApprovalRequest req = pending.get(i);
            System.out.printf("   Queue Position #%d: ID=%s, Booking=%s, Resource=%s, Priority=%s%n",
                    i + 1, req.getId(), req.getBookingId(), req.getResourceId(), req.getPriority());
        }

        System.out.println("\n4. Employee (Aarav) attempts to approve request (Unauthorized role check)...");
        User employee = userRepo.findById("U-01").orElseThrow();
        try {
            approvalService.approveNext(employee);
            System.err.println("   [ERROR] Unauthorized role was allowed to approve!");
        } catch (UnauthorizedApprovalException e) {
            System.out.println("   [EXPECTED UNCHECKED EXCEPTION CAUGHT]: " + e.getMessage());
        }

        System.out.println("\n5. Manager (Priya) approves next highest-priority request (URGENT Boardroom)...");
        User manager = userRepo.findById("U-02").orElseThrow();
        ApprovalRequest approvedReq = approvalService.approveNext(manager);
        Booking updatedBooking = bookingRepo.findById(approvedReq.getBookingId()).orElseThrow();
        System.out.println("   [APPROVAL SUCCESSFUL] Approved Request: " + approvedReq.getId());
        System.out.println("   Booking " + updatedBooking.getId() + " Status Transitioned To: " + updatedBooking.getStatus());

        System.out.println("\n6. Remaining Queue Size: " + approvalService.getPendingCount());

        System.out.println("\n================================================================================");
        System.out.println("   A1 Core Java Practical Verification Completed Successfully!                  ");
        System.out.println("================================================================================");
    }

    private void runInteractiveMenu() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Interactive console menu active. Press 1 for quick demo, 0 to exit.");
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine();
            if (line.equals("1")) {
                runAutomatedDemonstration();
            } else if (line.equals("0")) {
                break;
            }
        }
    }
}
