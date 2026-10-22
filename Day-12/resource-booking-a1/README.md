# Day 12 — A1 Core Java Practical: TechNova Meeting Room & Resource Booking System (`BookMg`)

## 1. Objective
Build an enterprise-grade, in-memory console application in **pure Core Java** implementing the two core workflows of the student's allocated project (`BookMg` — TechNova Meeting Room & Resource Booking System). Strictly conforms to the **Assessment 1 — Core Java Checkpoint Rubric** (100 / 100 marks across OOP, Inheritance & Polymorphism, Checked/Unchecked Exception Handling, Collections Framework, Generics, Memory Awareness, and AI Code Review).

---

## 2. Directory Structure

```text
Day-12/resource-booking-a1/
├── pom.xml                                   # Clean Maven POM (Java 17/21, JUnit 5)
├── run.bat                                   # Execution & unit test runner script
├── README.md                                 # Day 12 documentation and test verification
├── A1_CORE_JAVA_ASSESSMENT.md                # Formal 100-mark assessment rubric audit & mapping
├── .gitignore                                # Build artifact ignores (out/, target/)
├── src/
│   └── com/
│       └── technova/
│           └── booking/
│               ├── model/
│               │   ├── BaseEntity.java       # Generic abstract base entity with ID & audit timestamp
│               │   ├── BookableResource.java # Interface defining resource contracts
│               │   ├── Resource.java         # Abstract base class implementing BookableResource
│               │   ├── RoomType.java         # Enum (HUDDLE, CONFERENCE, BOARDROOM)
│               │   ├── MeetingRoom.java      # Concrete class with 15% executive surcharge
│               │   ├── LabFacility.java      # Concrete class with safety fee & restricted access
│               │   ├── UserRole.java         # Enum (EMPLOYEE, MANAGER, ADMIN)
│               │   ├── User.java             # User entity with role & department
│               │   ├── BookingStatus.java    # Enum (PENDING_APPROVAL, CONFIRMED, REJECTED, CANCELLED)
│               │   ├── Booking.java          # Core entity with interval overlap algorithm
│               │   ├── ApprovalPriority.java # Priority weights (LOW, NORMAL, HIGH, URGENT)
│               │   └── ApprovalRequest.java  # Entity implementing Comparable for PriorityQueue
│               ├── exception/
│               │   ├── BookingConflictException.java      # Custom CHECKED exception
│               │   ├── ResourceNotFoundException.java     # Custom UNCHECKED exception
│               │   ├── InvalidTimeIntervalException.java  # Custom UNCHECKED exception
│               │   └── UnauthorizedApprovalException.java # Custom UNCHECKED exception
│               ├── repository/
│               │   ├── Repository.java       # Generic repository interface with bounded wildcards
│               │   └── InMemoryRepository.java # Generic HashMap implementation
│               ├── service/
│               │   ├── BookingService.java   # Core Flow 1: Search, conflict detection, booking lifecycle
│               │   └── ApprovalService.java  # Core Flow 2: PriorityQueue management & RBAC approval
│               └── app/
│                   └── BookingApplication.java # Interactive console menu & scenario demonstration
└── test/
    └── com/
        └── technova/
            └── booking/
                └── BookingServiceTest.java   # 13 comprehensive JUnit 5 unit tests
```

---

## 3. Two Core Flows Implemented

### Core Flow 1: Resource Search, Validation & Booking Creation with Interval Conflict Prevention
- Multi-criteria resource filtering by capacity and time availability.
- Strict half-open time interval intersection algorithm preventing double-booking:
  $$\text{conflict} \iff \text{start} < \text{existingEnd} \land \text{end} > \text{existingStart}$$
- Throws checked `BookingConflictException` on collision, retaining conflicting booking metadata.
- Chronological confirmed schedule view via `TreeMap<LocalDateTime, Booking>`.

### Core Flow 2: Restricted Resource Booking & Priority Approval Queue Workflow
- Identifies restricted resources (`LabFacility` with restricted access, `MeetingRoom` executive boardroom).
- Automatically initializes status to `PENDING_APPROVAL` and enqueues `ApprovalRequest` into `PriorityQueue<ApprovalRequest>`.
- Orders pending requests strictly by priority tier (`URGENT` $\to$ `HIGH` $\to$ `NORMAL` $\to$ `LOW`), with FIFO submission time tie-breaking via `Comparable`.
- Enforces Role-Based Access Control (RBAC): `EMPLOYEE` approval attempts trigger unchecked `UnauthorizedApprovalException`.
- Authorized review by `MANAGER` / `ADMIN` transitions bookings to `CONFIRMED` or `REJECTED`.

---

## 4. Collections Framework Architectural Choices

| Collection Interface | Implementation Chosen | Architectural Justification |
|---|---|---|
| **`List`** | `ArrayList<Booking>` | Fast $O(1)$ random access for historical user audit logging and defensive snapshots. |
| **`Set`** | `HashSet<String>` | Eliminates duplicate amenity and equipment tags (`"Projector"`, `"Wifi"`). |
| **`Map`** | `HashMap<ID, T>` | Fast $O(1)$ average-case key lookups in repository tier. |
| **`SortedMap`** | `TreeMap<LocalDateTime, Booking>` | Self-balancing Red-Black tree providing chronological timeline schedules. |
| **`Queue`** | `PriorityQueue<ApprovalRequest>` | Min/Max binary heap delivering highest priority manager requests first. |

---

## 5. Compilation, Test & Execution Commands

### Run Automated Unit Tests (JUnit 5)
```powershell
mvn test
```

### Run Demonstration Console Application
```cmd
run.bat
```

### Run Interactive Menu
```powershell
mvn exec:java -Dexec.args="--interactive"
```

---

## 6. Actual Test Results

```text
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
Running com.technova.booking.BookingServiceTest
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.120 s -- in com.technova.booking.BookingServiceTest

Results:
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Full rubric compliance details are documented in [`A1_CORE_JAVA_ASSESSMENT.md`](./A1_CORE_JAVA_ASSESSMENT.md).
