package com.technova.memorylab.experiment;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.List;

/**
 * HeapExhaustionExperiment
 *
 * Demonstrates heap memory allocation and exhaustion leading to
 * {@link OutOfMemoryError} (Java heap space).
 *
 * The Java Heap is the runtime data area from which memory for all class instances
 * and arrays is allocated. The heap is created upon JVM startup and managed by an
 * automatic garbage collector (such as G1, Parallel, or ZGC).
 *
 * Key Concepts & Reality Checks:
 * - When running with -Xmx64m, the application payload will NEVER reach 100% of 64 MiB.
 * - Why? The JVM reserves portions of the heap for:
 *     1. Internal GC data structures (e.g., G1 remember sets, card tables, region headers)
 *     2. Java runtime bootstrap objects, core class metadata, string pool entries
 *     3. Object overhead: byte[] arrays include an object header (12-16 bytes with compressed oops)
 *        plus array length (4 bytes) and 8-byte boundary padding
 *     4. Survivor spaces / Young Gen vs Old Gen partition ratios
 *     5. ArrayList reference pointers (4 or 8 bytes per slot)
 */
public class HeapExhaustionExperiment {

    // 1 MiB chunk size (1,048,576 bytes)
    public static final int CHUNK_SIZE_BYTES = 1024 * 1024;
    private static final int LOG_INTERVAL_CHUNKS = 5; // Log every 5 MiB to keep output clean

    /**
     * Executes the heap exhaustion experiment.
     * Retains strong references in an ArrayList so objects remain reachable
     * from GC roots (the active stack frame).
     *
     * @return approximate payload in MiB successfully allocated before failure
     */
    public long run() {
        System.out.println("================================================================================");
        System.out.println(" EXPERIMENT: OutOfMemoryError - Heap Space Exhaustion");
        System.out.println("================================================================================");

        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();

        long initMb = heapUsage.getInit() / (1024 * 1024);
        long maxMb = heapUsage.getMax() / (1024 * 1024);
        long commMb = heapUsage.getCommitted() / (1024 * 1024);

        System.out.println(" Configured Heap Limits from MemoryMXBean:");
        System.out.println("   - Initial Heap (-Xms)   : " + initMb + " MiB (" + heapUsage.getInit() + " bytes)");
        System.out.println("   - Max Allowed Heap (-Xmx): " + maxMb + " MiB (" + heapUsage.getMax() + " bytes)");
        System.out.println("   - Committed at Start    : " + commMb + " MiB");
        System.out.println("   - Allocation Chunk Size : 1 MiB (1,048,576 bytes)");
        System.out.println(" Starting sequential allocations in 1 MiB blocks...\n");

        List<byte[]> retainedList = new ArrayList<>();
        long allocatedChunks = 0;
        long startTime = System.currentTimeMillis();

        try {
            while (true) {
                // Allocate 1 MiB byte array and keep reachable in list
                byte[] chunk = new byte[CHUNK_SIZE_BYTES];
                // Touch the first and last byte to prevent lazy paging optimizations
                chunk[0] = (byte) (allocatedChunks & 0xFF);
                chunk[CHUNK_SIZE_BYTES - 1] = (byte) 0xAA;
                retainedList.add(chunk);
                allocatedChunks++;

                if (allocatedChunks % LOG_INTERVAL_CHUNKS == 0) {
                    MemoryUsage current = memoryBean.getHeapMemoryUsage();
                    long usedMb = current.getUsed() / (1024 * 1024);
                    long committedMb = current.getCommitted() / (1024 * 1024);
                    System.out.printf("   [+] Allocated payload: %3d MiB | JVM Heap Used: %3d MiB | Committed: %3d MiB%n",
                            allocatedChunks, usedMb, committedMb);
                }
            }
        } catch (OutOfMemoryError oome) {
            long duration = System.currentTimeMillis() - startTime;
            long payloadMiB = allocatedChunks;
            long payloadBytes = allocatedChunks * (long) CHUNK_SIZE_BYTES;

            // CRITICAL: Immediately release the retained list references BEFORE attempting any printing!
            // Otherwise, the heap has zero available bytes, and System.out.println() will throw
            // a secondary OutOfMemoryError when allocating internal String/char[] buffers.
            retainedList.clear();
            retainedList = null;

            System.out.println("\n[!] java.lang.OutOfMemoryError: Java heap space caught successfully!");
            System.out.println("    - Approximate Retained Payload : " + payloadMiB + " MiB (" + payloadBytes + " bytes)");
            System.out.println("    - Chunks Allocated (1 MiB each): " + allocatedChunks);
            System.out.println("    - Time to Exhaustion          : " + duration + " ms");
            System.out.println("    - Configured -Xmx Ceiling      : " + maxMb + " MiB");
            System.out.printf("    - Effective Payload Efficiency : %.2f%%%n", (payloadMiB * 100.0) / Math.max(1, maxMb));

            System.out.println("\nDiagnostic Analysis:");
            System.out.println("    1. Payload vs Heap Discrepancy:");
            System.out.println("       The application allocated ~" + payloadMiB + " MiB of raw byte payload before OOM,");
            System.out.println("       leaving ~" + (maxMb - payloadMiB) + " MiB consumed by JVM runtime structures.");
            System.out.println("    2. Overhead Contributors:");
            System.out.println("       - HotSpot byte[] array headers (16 bytes mark word + klass word + length)");
            System.out.println("       - ArrayList internal Object[] reference array resizing (4-8 bytes/ptr)");
            System.out.println("       - Garbage Collector internal metadata (G1 card tables, mark bitmaps, RSet)");
            System.out.println("       - Core system objects loaded by the bootstrap and app class loaders");

            return payloadMiB;
        } finally {
            // Guarantee reference release in case of unexpected termination
            if (retainedList != null) {
                retainedList.clear();
                retainedList = null;
            }
        }
    }

    /**
     * Standalone main method intended to be launched with restricted heap flags.
     * Example:
     *   java -Xms16m -Xmx64m com.technova.memorylab.experiment.HeapExhaustionExperiment
     */
    public static void main(String[] args) {
        HeapExhaustionExperiment experiment = new HeapExhaustionExperiment();
        long payload = experiment.run();
        // Machine-readable result tag for automated test scripts and CSV logging
        System.out.println("\nRESULT_TAG: HEAP_PAYLOAD_MIB=" + payload);
    }
}
