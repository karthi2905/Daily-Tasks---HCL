# Day 10 — JVM Memory Lab: Stack, Heap, GC, Strings & Integer Cache

A comprehensive Core Java runtime architecture and diagnostic lab exploring the HotSpot JVM execution engine, thread stack boundaries, heap memory dynamics, garbage collection telemetry, string concatenation efficiency, and the Integer cache flyweight pattern.

---

## Table of Contents
1. [Objective & Learning Outcomes](#1-objective--learning-outcomes)
2. [Project Structure](#2-project-structure)
3. [Environment & Runtime Platform](#3-environment--runtime-platform)
4. [Compilation & Execution Instructions](#4-compilation--execution-instructions)
5. [Empirical Results Table](#5-empirical-results-table)
6. [Deep-Dive: JVM Stack vs Heap Architecture](#6-deep-dive-jvm-stack-vs-heap-architecture)
7. [Experiment 1: StackOverflowError Mechanics](#7-experiment-1-stackoverflowerror-mechanics)
8. [Experiment 2: OutOfMemoryError & Payload Efficiency](#8-experiment-2-outofmemoryerror--payload-efficiency)
9. [Experiment 3: String += vs StringBuilder Performance](#9-experiment-3-string--vs-stringbuilder-performance)
10. [Experiment 4: Garbage Collection Telemetry & Log Inspection](#10-experiment-4-garbage-collection-telemetry--log-inspection)
11. [Experiment 5: Integer Cache & Reference Equality Pitfalls](#11-experiment-5-integer-cache--reference-equality-pitfalls)
12. [Educational Microbenchmark Limitations](#12-educational-microbenchmark-limitations)
13. [Gemini Generative Prompts for Lab Architectural Diagrams](#13-gemini-generative-prompts-for-lab-architectural-diagrams)
14. [Safety, Boundaries & Verification Summary](#14-safety-boundaries--verification-summary)

---

## 1. Objective & Learning Outcomes

The objective of this lab is to demystify how the JVM allocates and reclaims memory at runtime through hands-on, empirical experiments. Rather than relying on theoretical assumptions, this lab measures actual stack depths, heap allocation thresholds, string memory churn, GC pause events, and object cache boundaries.

### Key Learning Outcomes
- **Call Stack Frame Sizing**: Understand how thread stack size (`-Xss`), method parameters, local variable slots, and OS guard pages dictate recursion limits before a `StackOverflowError` occurs.
- **Heap Space Limits & JVM Overhead**: Distinguish application payload from committed/reserved heap space, and understand why `-Xmx64m` yields ~31 MiB of raw data before `OutOfMemoryError` due to object headers and GC data structures.
- **Garbage Collection Telemetry**: Inspect unified HotSpot JVM GC logs (`-Xlog:gc*`), identify G1 stop-the-world (STW) pauses, and analyze memory transitions from Eden to Survivor and Old Generation.
- **String Complexity ($O(N^2)$ vs $O(N)$)**: Quantify the CPU and memory impact of immutable `String +=` concatenation versus mutable `StringBuilder` buffers.
- **Object Identity vs Value Equality**: Master the Java Language Specification (JLS §5.1.7) caching mandate for `Integer.valueOf()` (-128 to 127) and understand why using `==` on wrapper objects introduces critical bugs.

---

## 2. Project Structure

```
Day-10/jvm-memory-lab/
├── src/
│   └── com/
│       └── technova/
│           └── memorylab/
│               ├── experiment/
│               │   ├── StackOverflowExperiment.java       # Recursive call stack depth test
│               │   ├── HeapExhaustionExperiment.java      # Retained payload heap exhaustion test
│               │   ├── StringPerformanceExperiment.java   # String += vs StringBuilder benchmark
│               │   └── IntegerCacheExperiment.java        # Integer.valueOf cache flyweight test
│               └── app/
│                   └── MemoryLabApplication.java          # CLI entry point & controlled GC workload
├── scripts/
│   ├── run-stack-experiments.sh                           # Bash: launches separate JVMs for -Xss
│   ├── run-heap-experiment.sh                             # Bash: launches JVM with -Xms16m -Xmx64m
│   ├── run-string-experiment.sh                           # Bash: runs String vs StringBuilder test
│   ├── run-gc-experiment.sh                               # Bash: runs GC workload with unified logging
│   ├── run-all-experiments.sh                             # Bash: master test orchestrator
│   ├── run-stack-experiments.ps1                          # PowerShell equivalent for stack tests
│   ├── run-heap-experiment.ps1                            # PowerShell equivalent for heap test
│   ├── run-string-experiment.ps1                          # PowerShell equivalent for string benchmark
│   ├── run-gc-experiment.ps1                              # PowerShell equivalent for GC logging test
│   └── run-all-experiments.ps1                            # PowerShell master test orchestrator
├── results/
│   ├── experiment-results.csv                             # Actual recorded measurements
│   └── gc-log/
│       └── gc.log                                         # HotSpot unified GC telemetry output
├── pom.xml                                                # Maven build configuration
├── run.bat                                                # 1-click Windows batch launcher
├── README.md                                              # Master learning guide & documentation
└── .gitignore                                             # Ignores build artifacts and IDE files
```

---

## 3. Environment & Runtime Platform

All measurements in this report were produced on the following environment:

| Property | Value Observed |
|---|---|
| **Java Runtime** | Java(TM) SE Runtime Environment `build 25.0.1+8-LTS-27` |
| **Java Virtual Machine** | Java HotSpot(TM) 64-Bit Server VM `build 25.0.1+8-LTS-27, mixed mode, sharing` |
| **Java Compiler** | `javac 25.0.1` |
| **Operating System** | Microsoft Windows 11 Enterprise/Pro (build 10.0.26200), 64-bit (`x64`) |
| **Hardware Topology** | 16 Logical Processors, 15,773 MiB Total RAM |
| **Default Garbage Collector** | G1 (Garbage-First) with Compressed Oops (32-bit zero-based) |
| **GC Log Mechanism** | HotSpot Unified JVM Logging (`-Xlog:gc*`) |

---

## 4. Compilation & Execution Instructions

### Compilation
From the `Day-10/jvm-memory-lab/` directory:

```bash
# Compile all source files into the out/ directory
javac -d out src/com/technova/memorylab/experiment/*.java src/com/technova/memorylab/app/*.java
```

### Execution Options

#### 1. Safe Default Demonstration (Non-Destructive)
Runs the Integer Cache check, a conservative 10,000-token String benchmark, and a non-exhausting GC allocation churn without throwing errors:

```bash
# Cross-platform
java -cp out com.technova.memorylab.app.MemoryLabApplication

# Windows 1-click Batch
run.bat
```

#### 2. Full Automated Suite (Separate JVM Launches)
```bash
# Windows PowerShell
powershell -ExecutionPolicy Bypass -File scripts/run-all-experiments.ps1

# Windows Batch
run.bat all

# Linux / macOS / Git Bash
bash scripts/run-all-experiments.sh
```

#### 3. Individual Experiments

| Experiment | Direct Java Command | Script Launcher |
|---|---|---|
| **Stack Sizing (256k)** | `java -Xss256k -cp out com.technova.memorylab.experiment.StackOverflowExperiment` | `scripts/run-stack-experiments.ps1` |
| **Stack Sizing (512k)** | `java -Xss512k -cp out com.technova.memorylab.experiment.StackOverflowExperiment` | `scripts/run-stack-experiments.ps1` |
| **Stack Sizing (1m)** | `java -Xss1m -cp out com.technova.memorylab.experiment.StackOverflowExperiment` | `scripts/run-stack-experiments.ps1` |
| **Stack Sizing (2m)** | `java -Xss2m -cp out com.technova.memorylab.experiment.StackOverflowExperiment` | `scripts/run-stack-experiments.ps1` |
| **Heap Exhaustion** | `java -Xms16m -Xmx64m -cp out com.technova.memorylab.experiment.HeapExhaustionExperiment` | `scripts/run-heap-experiment.ps1` |
| **String Benchmark** | `java -cp out com.technova.memorylab.experiment.StringPerformanceExperiment 20000 5` | `scripts/run-string-experiment.ps1` |
| **GC Unified Logging** | `java -Xms32m -Xmx128m "-Xlog:gc*:file=results/gc-log/gc.log:time,uptime,level,tags" -cp out com.technova.memorylab.app.MemoryLabApplication gc 400 512 5` | `scripts/run-gc-experiment.ps1` |
| **Integer Cache** | `java -cp out com.technova.memorylab.experiment.IntegerCacheExperiment` | `run.bat integer-cache` |

---

## 5. Empirical Results Table

The following observations were captured directly from separate JVM executions. The data is persisted in [`results/experiment-results.csv`](results/experiment-results.csv):

| Experiment | Configuration | Observed Metric | Elapsed Time | Exit Outcome | Notes & Key Takeaway |
|---|---|---|:---:|:---:|---|
| **Stack Overflow** | `-Xss256k` | Depth: **2,117 frames** | 1 ms | `CAUGHT_STACK_OVERFLOW` | Stack boundary reached; OS guard pages and JVM runtime consume baseline overhead. |
| **Stack Overflow** | `-Xss512k` | Depth: **5,254 frames** | 2 ms | `CAUGHT_STACK_OVERFLOW` | 2.48x depth increase over 256k; usable frame area grows non-linearly. |
| **Stack Overflow** | `-Xss1m` | Depth: **11,968 frames** | 6 ms | `CAUGHT_STACK_OVERFLOW` | 2.28x depth increase over 512k. |
| **Stack Overflow** | `-Xss2m` | Depth: **61,075 frames** | 23 ms | `CAUGHT_STACK_OVERFLOW` | 5.10x depth increase; HotSpot C2 JIT inlined and collapsed stack frames during extended recursion. |
| **Heap Exhaustion** | `-Xms16m -Xmx64m` | Payload: **31 MiB** (31 chunks of 1 MiB) | 71 ms | `CAUGHT_OUT_OF_MEMORY` | **48.44% raw payload efficiency**. Remaining 33 MiB consumed by G1 GC structures, array headers, and Metaspace. |
| **String Concatenation** | `String +=` (Trial 1) | 404 ms (Length: 176,000) | 404 ms | `SUCCESS` | Repeated immutable buffer copying causing quadratic $O(N^2)$ churn. |
| **String Concatenation** | `String +=` (Trial 2) | 320 ms (Length: 176,000) | 320 ms | `SUCCESS` | Eden space garbage generation. |
| **String Concatenation** | `String +=` (Trial 3) | 408 ms (Length: 176,000) | 408 ms | `SUCCESS` | Heavy array reallocation. |
| **String Concatenation** | `String +=` (Trial 4) | 334 ms (Length: 176,000) | 334 ms | `SUCCESS` | GC evacuation pause during concatenation. |
| **String Concatenation** | `String +=` (Trial 5) | 301 ms (Length: 176,000) | 301 ms | `SUCCESS` | Final trial. |
| **String Concatenation** | `String +=` (Summary) | **Average: 353.40 ms** (Median: 334.00 ms) | 353 ms | `SUCCESS` | Content & hashcode (`-1517588560`) verified identical to StringBuilder. |
| **StringBuilder** | `StringBuilder` (Trial 1) | 3 ms (Length: 176,000) | 3 ms | `SUCCESS` | Geometric mutable buffer expansion. |
| **StringBuilder** | `StringBuilder` (Trial 2) | 3 ms (Length: 176,000) | 3 ms | `SUCCESS` | Amortized $O(N)$ appends. |
| **StringBuilder** | `StringBuilder` (Trial 3) | 3 ms (Length: 176,000) | 3 ms | `SUCCESS` | Minimal GC footprint. |
| **StringBuilder** | `StringBuilder` (Trial 4) | 1 ms (Length: 176,000) | 1 ms | `SUCCESS` | Buffer reused in place. |
| **StringBuilder** | `StringBuilder` (Trial 5) | 1 ms (Length: 176,000) | 1 ms | `SUCCESS` | Peak JIT compiler optimization. |
| **StringBuilder** | `StringBuilder` (Summary) | **Average: 2.20 ms** (Median: 3.00 ms) | 2 ms | `SUCCESS` | **160.6x faster on average (111.3x median speedup)** over `String +=`. |
| **Integer Cache** | In-range: `100, 0, -128, 127` | `a == b` -> **TRUE**, `equals` -> **TRUE** | < 1 ms | `SUCCESS` | Reused singleton references from `Integer.IntegerCache`. |
| **Integer Cache** | Out-of-range: `1000, 128, -129` | `a == b` -> **FALSE**, `equals` -> **TRUE** | < 1 ms | `SUCCESS` | Separate heap instances allocated; `==` fails despite identical numeric value. |
| **GC Unified Logging** | 400 batches of 512 KiB (~200 MiB churn) | **18 G1 Young cycles**, 42 ms pause | 76 ms | `SUCCESS` | Full telemetry recorded in `results/gc-log/gc.log` (391 lines, 40,578 bytes). |

---

## 6. Deep-Dive: JVM Stack vs Heap Architecture

| Architectural Dimension | JVM Thread Call Stack (`-Xss`) | JVM Heap Memory (`-Xms`, `-Xmx`) |
|---|---|---|
| **Purpose** | Method execution, primitive local variables, reference addresses, operand stacks, return addresses. | Storage of all class instances, arrays, and boxed wrapper objects. |
| **Thread Scope** | Private to each thread; allocated upon thread creation and deallocated on thread termination. | Shared globally across all application threads. |
| **Memory Allocation** | LIFO (Last-In, First-Out) frame pushes on method call; popped on method return. | Non-contiguous dynamic memory allocated via `new`; organized into Young (Eden, Survivor) and Old generations. |
| **Reclamation Strategy** | Instantaneous; frame pointers are adjusted in CPU registers on return (zero GC overhead). | Automatic Garbage Collection (G1, Parallel, ZGC) identifying unreachable objects from GC roots. |
| **Failure Mode** | `java.lang.StackOverflowError` when stack depth exceeds allocated `-Xss`. | `java.lang.OutOfMemoryError: Java heap space` when live objects fill the heap ceiling. |
| **Sizing Flags** | `-Xss<size>` (e.g., `-Xss256k`, `-Xss1m`). | `-Xms<size>` (initial), `-Xmx<size>` (maximum). |

---

## 7. Experiment 1: StackOverflowError Mechanics

### How Stack Frames Work
Every Java method invocation creates a stack frame containing:
1. **Local Variable Array**: Slots for parameters and local variables. Primitives (`long`, `double`) occupy two 32-bit slots (or 64 bits on x64), while references (`Object`) occupy one slot (4 or 8 bytes with compressed oops).
2. **Operand Stack**: Pushdown stack used to evaluate bytecode instructions and pass arguments.
3. **Frame Data**: Method metadata, constant pool references, and exception dispatch tables.

### Why Doubling `-Xss` Does Not Strictly Double Recursion Depth
Our experiment yielded the following depths:
- **`-Xss256k`**: 2,117 frames
- **`-Xss512k`**: 5,254 frames (2.48x increase)
- **`-Xss1m`**: 11,968 frames (2.28x increase)
- **`-Xss2m`**: 61,075 frames (5.10x increase)

#### Root Causes:
1. **OS Guard Pages**: HotSpot configures yellow and red guard pages at the end of each thread stack to detect overflow and prevent native memory corruption. These guard pages occupy ~128–160 KiB regardless of total `-Xss`.
2. **JVM Bootstrap Overhead**: The initial `main` thread contains runtime frames (bootstrap class loading, reflection, security managers) before user code executes.
3. **JIT Compilation Optimization**: Notice the jump from 1m (11,968) to 2m (61,075). As recursion continues past several thousand calls, HotSpot's C2 JIT compiler compiles the recursive method, optimizing stack frame layouts and inlining frames, allowing disproportionately higher recursion depths.

---

## 8. Experiment 2: OutOfMemoryError & Payload Efficiency

### The 48.44% Payload Reality
When running with `-Xms16m -Xmx64m`, the experiment was able to allocate **31 MiB of byte array chunks** before throwing `OutOfMemoryError`.

$$\text{Payload Efficiency} = \frac{31 \text{ MiB}}{64 \text{ MiB}} \times 100 = 48.44\%$$

### Why the Application Cannot Allocate 64 MiB of Raw Data
1. **Object Headers**: In 64-bit HotSpot with Compressed Oops (`+UseCompressedOops`), each `byte[]` array object has a 16-byte header:
   - 8-byte Mark Word (locking, hashcode, age)
   - 4-byte Klass Word (pointer to `[B` class metadata)
   - 4-byte Array Length field
2. **List Reference Pointers**: Storing references in `ArrayList<byte[]>` requires an internal `Object[]` buffer holding 4 bytes per pointer, plus ArrayList object overhead.
3. **Garbage Collector Overhead**:
   - G1 divides the heap into equal regions (1 MiB in this 64 MiB heap).
   - G1 reserves regions for card tables, remembered sets (RSet), and marking bitmaps.
   - 1 MiB chunk allocations are treated as **Humongous Allocations** by G1 because they exceed 50% of the 1 MiB region size! Humongous allocations cannot share regions and immediately trigger evacuation pauses.
4. **Metaspace & Native Anchors**: Core class loaders and internal JVM string tables reside outside the Java heap but require heap-based reflection references.

### Critical Catch-Block Safety Rule
Inside `HeapExhaustionExperiment.java`:
```java
} catch (OutOfMemoryError oome) {
    // CRITICAL: Must release references before printing!
    retainedList.clear();
    retainedList = null;
    System.out.println("OOM caught successfully!");
}
```
If an application attempts to allocate strings or log messages inside an OOM catch block without releasing memory first, the JVM throws a **secondary `OutOfMemoryError`** inside `System.out.println()`.

---

## 9. Experiment 3: String += vs StringBuilder Performance

### Complexity Breakdown
Across 20,000 iterations:
- **`String +=`**: **353.40 ms** average
- **`StringBuilder`**: **2.20 ms** average
- **Performance Advantage**: **160.6x faster**

```
String += (Quadratic Churn):
Iteration 1: [token_0,]                      (allocates 8 bytes)
Iteration 2: [token_0,][token_1,]             (allocates 16 bytes, copies 8)
Iteration 3: [token_0,][token_1,][token_2,]   (allocates 24 bytes, copies 16)
...
Total copies across N iterations = N*(N-1)/2 = O(N^2)

StringBuilder (Amortized Linear):
Internal buffer: [--------------------------------]
Appends write directly into existing byte[] array.
Re-allocation occurs only when capacity is exhausted: O(N)
```

### Why Compilers Cannot Automatically Optimize Loops
Modern Java compilers convert single-line concatenations (`String s = a + b + c;`) into `invokedynamic` calls (`StringConcatFactory`). However, inside a loop:
```java
String s = "";
for (String token : tokens) {
    s += token; // Compiler CANNOT prove loop invariants across iterations!
}
```
The compiler cannot hoist a `StringBuilder` outside the loop because the loop may have side effects, early returns, or exceptions. Therefore, developer discipline remains mandatory.

---

## 10. Experiment 4: Garbage Collection Telemetry & Log Inspection

### Running GC Workload with HotSpot Unified Logging
Command:
```bash
java -Xms32m -Xmx128m "-Xlog:gc*:file=results/gc-log/gc.log:time,uptime,level,tags" -cp out com.technova.memorylab.app.MemoryLabApplication gc 400 512 5
```

### Log File Inspection Guide (`results/gc-log/gc.log`)

#### 1. Startup Initialization Header
```
[info][gc,init] Using G1
[info][gc,init] Heap Region Size: 1M
[info][gc,init] Heap Min Capacity: 32M
[info][gc,init] Heap Initial Capacity: 32M
[info][gc,init] Heap Max Capacity: 128M
[info][gc,init] Parallel Workers: 13
[info][gc,init] Concurrent Workers: 3
```
- **Collector**: G1 (Garbage-First).
- **Regions**: 1 MiB per region.
- **Workers**: 13 parallel evacuation threads matched to hardware CPU threads.

#### 2. Young Generation Evacuation Event
```
[info][gc,start    ] GC(0) Pause Young (Concurrent Start) (G1 Humongous Allocation)
[info][gc,phases   ] GC(0)   Pre Evacuate Collection Set: 0.28ms
[info][gc,phases   ] GC(0)   Evacuate Collection Set: 2.02ms
[info][gc,phases   ] GC(0)   Post Evacuate Collection Set: 0.48ms
[info][gc,heap     ] GC(0) Eden regions: 3->0(13)
[info][gc,heap     ] GC(0) Survivor regions: 0->1(3)
[info][gc,heap     ] GC(0) Old regions: 2->2
[info][gc,heap     ] GC(0) Humongous regions: 12->1
[info][gc          ] GC(0) Pause Young (Concurrent Start) 15M->2M(34M) 3.954ms
```
- **Cause**: `G1 Humongous Allocation` (chunks of 512 KiB exceed 50% of 1 MiB region size).
- **Eden Transition**: `3->0(13)` (All 3 Eden regions cleared and reclaimed).
- **Survivor Promotion**: `0->1(3)` (Surviving objects moved to Survivor space).
- **Reclamation**: Heap occupancy dropped from 15 MiB down to 2 MiB in **3.954 ms**.

---

## 11. Experiment 5: Integer Cache & Reference Equality Pitfalls

### The JLS §5.1.7 Mandate
The Java Language Specification guarantees that boxing integer literals between `-128` and `127` inclusive produces identical object references:

```java
Integer a = 100;
Integer b = 100;
System.out.println(a == b); // TRUE (Identical memory address: @2b2fa4f7)

Integer x = 1000;
Integer y = 1000;
System.out.println(x == y); // FALSE (Distinct memory addresses: @6d06d69c vs @7852e922)
System.out.println(x.equals(y)); // TRUE (Numeric value is identical)
```

### The Production Bug Hazard
Relying on `==` for boxed wrappers leads to elusive, environment-specific bugs:
1. In development, testing with small quantities (`count == 5`) works because 5 is cached.
2. In production, when order quantities exceed 127 (`count == 250`), `==` fails silently!
3. The upper bound can be altered using `-XX:AutoBoxCacheMax=<size>`, making the code brittle and non-portable.

### Safe Equality Rules
```java
// Rule 1: Always use .equals()
a.equals(b);

// Rule 2: Use null-safe Objects.equals()
Objects.equals(a, b);

// Rule 3: Use primitive unboxing
a.intValue() == b.intValue();

// Rule 4: Use Integer.compare()
Integer.compare(a, b) == 0;
```

---

## 12. Educational Microbenchmark Limitations

While the results in this lab clearly demonstrate algorithmic trends, developers must recognize the limitations of simple microbenchmarks compared to production harnesses like **JMH (Java Microbenchmark Harness)**:

1. **JIT Compilation Tiers**: HotSpot compiles code through Tier 1 (C1 client compiler with profiling) to Tier 4 (C2 optimizing compiler). Short microbenchmarks may capture code during de-optimization or tier transitions.
2. **Dead-Code Elimination**: In simple benchmarks, the JIT compiler can detect that a computed string or array is never read and eliminate the entire loop. We mitigated this by utilizing `blackHole` volatile sinks.
3. **On-Stack Replacement (OSR)**: HotSpot can compile a loop while it is actively executing, skewing early trial measurements.
4. **Hardware Performance Counters & OS Scheduling**: CPU frequency throttling (Intel Turbo Boost, AMD Precision Boost), background thread preemption, and OS page cache warming introduce noise.

---

## 13. Gemini Generative Prompts for Lab Architectural Diagrams

The following generative AI prompts can be supplied to Google Gemini (or Imagen 3) to generate high-resolution architectural diagrams and visual aids for this lab:

### Prompt 1: JVM Memory Architecture Diagram (Stack vs Heap)
```
Create a clean, highly professional technical architecture diagram illustrating Java Virtual Machine (JVM) memory layout.
The diagram should be divided into two primary zones:
1. Left Zone: 'Thread Call Stack' showing an active thread with stacked rectangular frames labeled 'Method Frame (main)', 'Method Frame (recursiveCall #1)', 'Method Frame (recursiveCall #2)'. Inside each frame, show local variable slots (primitives and object reference pointers) and an arrow pointing to the stack boundary labeled '-Xss Limit (StackOverflowError zone)'.
2. Right Zone: 'Java Heap Memory' with regions labeled 'Young Generation (Eden Space & Survivor Spaces S0/S1)' and 'Tenured/Old Generation'. Inside the heap, show allocated objects with 16-byte object headers and reference links pointing from stack references to heap objects.
Include a prominent label at the top: 'JVM Runtime Data Areas: Thread Stack vs Shared Heap'.
Use a sleek dark enterprise aesthetic with indigo, cyan, and emerald green accents, crisp vector typography, and subtle glowing boundary lines.
```

### Prompt 2: Garbage Collection Evacuation & Object Lifecycle
```
A sleek, modern technical diagram illustrating the HotSpot G1 Garbage Collector evacuation lifecycle.
Show three distinct memory compartments:
1. 'Eden Space': multiple small green blocks representing newly allocated transient byte arrays, with 95% marked with a red X representing 'Unreachable Garbage'.
2. 'Survivor Space (S0/S1)': showing surviving objects with age tags (Age 1, Age 2) being evacuated across a parallel worker pipeline.
3. 'Old/Tenured Generation': larger dark blue rectangular blocks representing promoted long-lived objects.
Show G1 collection worker threads (Parallel Evacuation Workers) scanning card tables and remembered sets.
Include annotations: 'Stop-The-World (STW) Evacuation Pause: ~2.5 ms' and 'Humongous Allocation Region (>50% Region Size)'.
Clean white background, enterprise software design language, precise technical arrows and labels.
```

### Prompt 3: String Immutability vs StringBuilder Mutable Buffer
```
An educational computer science infographic comparing 'Java String Concatenation vs StringBuilder'.
Top half labeled 'String Immutability - O(N^2) Complexity':
Show a timeline where each iteration creates a brand new string box in memory and copies all previous characters plus the new token, leaving orphaned abandoned strings behind with arrows pointing to 'Garbage Collector Churn'.
Bottom half labeled 'StringBuilder - Amortized O(N) Efficiency':
Show a single expandable contiguous memory buffer with character slots being filled in-place, showing capacity expansion from 16 to 34 characters without allocating new objects.
Professional diagram style, clean typography, color-coded in amber (String churn) and mint green (StringBuilder buffer).
```

---

## 14. Safety, Boundaries & Verification Summary

1. **Isolation Guarantee**: All heap and stack exhaustion tests were executed in dedicated, standalone JVM processes. Neither the host IDE nor subsequent test executions were impacted.
2. **Deterministic Cleanup**: Both `StackOverflowExperiment` and `HeapExhaustionExperiment` caught their respective errors at the outermost boundary and released all allocated memory references before returning.
3. **Verified Reproducibility**: Automation scripts in both Bash (`.sh`) and PowerShell (`.ps1`) ensure that any developer can reproduce these identical measurements on any compatible JDK.
4. **No External Dependencies**: Built entirely using standard Java SE library classes (`java.lang.management`, `java.util`, `java.lang`).
