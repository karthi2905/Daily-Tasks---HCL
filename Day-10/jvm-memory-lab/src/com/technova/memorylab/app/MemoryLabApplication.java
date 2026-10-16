package com.technova.memorylab.app;

import com.technova.memorylab.experiment.HeapExhaustionExperiment;
import com.technova.memorylab.experiment.IntegerCacheExperiment;
import com.technova.memorylab.experiment.StackOverflowExperiment;
import com.technova.memorylab.experiment.StringPerformanceExperiment;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.List;

/**
 * MemoryLabApplication
 *
 * Unified CLI dispatcher and application orchestrator for the JVM Memory Lab.
 * Supports isolated execution of individual experiments as well as a safe
 * comprehensive demonstration mode.
 *
 * Supported Command-Line Modes:
 *   - "stack"         : Executes call stack overflow experiment
 *   - "heap"          : Executes heap memory exhaustion experiment
 *   - "strings"       : Executes String concatenation vs StringBuilder benchmark
 *   - "integer-cache" : Executes Integer cache flyweight & equality analysis
 *   - "gc"            : Executes controlled non-destructive GC allocation workload
 *   - [no arguments]  : Runs the safe diagnostic suite without deliberate errors
 */
public class MemoryLabApplication {

    public static void main(String[] args) {
        printBanner();

        if (args.length == 0) {
            runSafeDefaultSuite();
            return;
        }

        String command = args[0].toLowerCase().trim();

        switch (command) {
            case "stack":
                System.out.println("\n[!] NOTE: To observe the effect of thread stack sizing (-Xss),");
                System.out.println("    launch in separate JVMs with specific flags (e.g., -Xss256k, -Xss512k, -Xss1m).");
                new StackOverflowExperiment().run();
                break;

            case "heap":
                System.out.println("\n[!] NOTE: For controlled heap exhaustion without freezing host system memory,");
                System.out.println("    launch in a dedicated JVM with restricted heap limits: -Xms16m -Xmx64m.");
                new HeapExhaustionExperiment().run();
                break;

            case "strings":
                int iterations = StringPerformanceExperiment.DEFAULT_ITERATIONS;
                int trials = StringPerformanceExperiment.DEFAULT_TRIALS;
                if (args.length >= 2) {
                    try {
                        iterations = Integer.parseInt(args[1]);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid iterations '" + args[1] + "'. Using default: " + iterations);
                    }
                }
                if (args.length >= 3) {
                    try {
                        trials = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid trials '" + args[2] + "'. Using default: " + trials);
                    }
                }
                new StringPerformanceExperiment().run(iterations, trials);
                break;

            case "integer-cache":
                new IntegerCacheExperiment().run();
                break;

            case "gc":
                int batches = 300;
                int chunkKb = 512;
                int retainPct = 5;
                if (args.length >= 2) {
                    try {
                        batches = Integer.parseInt(args[1]);
                    } catch (NumberFormatException ignored) {}
                }
                if (args.length >= 3) {
                    try {
                        chunkKb = Integer.parseInt(args[2]);
                    } catch (NumberFormatException ignored) {}
                }
                runControlledGcWorkload(batches, chunkKb, retainPct);
                break;

            case "help":
            case "--help":
            case "-h":
                printUsage();
                break;

            default:
                System.err.println("Error: Unknown experiment command '" + command + "'.");
                printUsage();
                System.exit(1);
        }
    }

    private static void printBanner() {
        System.out.println("================================================================================");
        System.out.println(" TechNova JVM Memory Lab — Stack, Heap, GC, Strings & Integer Cache");
        System.out.println(" Runtime: " + System.getProperty("java.runtime.name") + " (" + System.getProperty("java.version") + ")");
        System.out.println(" VM     : " + System.getProperty("java.vm.name") + " " + System.getProperty("java.vm.version"));
        System.out.println(" OS     : " + System.getProperty("os.name") + " " + System.getProperty("os.version") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("================================================================================");
    }

    private static void printUsage() {
        System.out.println("\nUsage: java com.technova.memorylab.app.MemoryLabApplication [command] [options]");
        System.out.println("Available Commands:");
        System.out.println("  stack                        Run StackOverflow recursion experiment");
        System.out.println("  heap                         Run Heap exhaustion experiment (-Xmx64m recommended)");
        System.out.println("  strings [iterations] [trials] Run String vs StringBuilder benchmark");
        System.out.println("  integer-cache                Run Integer Cache reference vs equals experiment");
        System.out.println("  gc [batches] [chunkKb]       Run controlled GC workload (produces GC churn)");
        System.out.println("  help                         Display this help message");
        System.out.println("  (no args)                    Run safe non-destructive demonstration suite");
    }

    /**
     * Runs a safe demonstration suite that performs non-destructive experiments.
     * Guaranteed never to crash the host process with OutOfMemoryError or StackOverflowError.
     */
    private static void runSafeDefaultSuite() {
        System.out.println("\n[*] Executing Safe Default Demonstration Suite (No deliberate crashes)");
        System.out.println("    For stack and heap failure tests, run individual experiments in fresh JVMs.\n");

        System.out.println("\n>>> [1/3] Running Integer Cache Analysis...");
        new IntegerCacheExperiment().run();

        System.out.println("\n>>> [2/3] Running String Performance Benchmark (Conservative 10,000 iterations)...");
        new StringPerformanceExperiment().run(10000, 3);

        System.out.println("\n>>> [3/3] Running Controlled GC Allocation Simulation (150 Batches)...");
        runControlledGcWorkload(150, 512, 5);

        System.out.println("\n================================================================================");
        System.out.println(" [SUCCESS] Safe Default Demonstration Suite completed successfully.");
        System.out.println("================================================================================");
    }

    /**
     * Executes a controlled, finite memory churn workload to generate garbage collection events.
     * Does NOT deliberately exhaust the heap.
     *
     * @param totalBatches number of allocation rounds
     * @param chunkSizeKb size of each byte array chunk in KiB
     * @param retentionRatePercent percentage of objects retained in a collection
     */
    public static void runControlledGcWorkload(int totalBatches, int chunkSizeKb, int retentionRatePercent) {
        System.out.println("================================================================================");
        System.out.println(" EXPERIMENT: Controlled Garbage Collection Allocation Workload");
        System.out.println("================================================================================");
        System.out.println(" Total Allocation Batches : " + totalBatches);
        System.out.println(" Chunk Size per Batch     : " + chunkSizeKb + " KiB");
        System.out.println(" Retention Rate           : " + retentionRatePercent + "% (retained in surviving list)");
        long totalSimulatedAllocMb = (totalBatches * (long) chunkSizeKb) / 1024;
        System.out.println(" Cumulative Churn Volume  : ~" + totalSimulatedAllocMb + " MiB");

        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        System.out.println("\n Active Garbage Collectors Detected:");
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            System.out.println("   - Name: " + gcBean.getName() + " | Collections so far: " + gcBean.getCollectionCount() +
                    " | Total GC Time: " + gcBean.getCollectionTime() + " ms");
        }

        MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage initialUsage = memBean.getHeapMemoryUsage();
        System.out.println("\n Heap State at Start:");
        System.out.printf("   - Used: %d MiB | Committed: %d MiB | Max: %d MiB%n",
                initialUsage.getUsed() / (1024 * 1024),
                initialUsage.getCommitted() / (1024 * 1024),
                initialUsage.getMax() / (1024 * 1024));

        long startTime = System.currentTimeMillis();
        List<byte[]> retainedObjects = new ArrayList<>();
        int chunkBytes = chunkSizeKb * 1024;
        long totalAllocated = 0;

        for (int i = 0; i < totalBatches; i++) {
            byte[] transientBuffer = new byte[chunkBytes];
            transientBuffer[0] = (byte) (i & 0xFF);
            transientBuffer[chunkBytes - 1] = (byte) 0x55;
            totalAllocated += chunkBytes;

            // Retain only a small fraction to simulate long-lived objects
            if (i % (100 / Math.max(1, retentionRatePercent)) == 0) {
                retainedObjects.add(transientBuffer);
            }
            // Other objects fall out of scope at the end of each loop iteration,
            // becoming immediately eligible for Young Generation (Eden) collection.
        }

        long duration = System.currentTimeMillis() - startTime;
        MemoryUsage finalUsage = memBean.getHeapMemoryUsage();

        System.out.println("\n Workload Completed in " + duration + " ms.");
        System.out.printf(" Total Memory Churned     : %.2f MiB%n", (totalAllocated / (1024.0 * 1024.0)));
        System.out.printf(" Retained Living Objects  : %d items (~%.2f MiB)%n",
                retainedObjects.size(), (retainedObjects.size() * chunkBytes) / (1024.0 * 1024.0));

        System.out.println("\n Heap State at End of Workload:");
        System.out.printf("   - Used: %d MiB | Committed: %d MiB | Max: %d MiB%n",
                finalUsage.getUsed() / (1024 * 1024),
                finalUsage.getCommitted() / (1024 * 1024),
                finalUsage.getMax() / (1024 * 1024));

        System.out.println("\n Garbage Collection Statistics Post-Workload:");
        long totalEvents = 0;
        long totalTimeMs = 0;
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            long count = gcBean.getCollectionCount();
            long time = gcBean.getCollectionTime();
            totalEvents += count;
            totalTimeMs += time;
            System.out.println("   - " + gcBean.getName() + " -> Collections: " + count + " cycles (" + time + " ms total pause)");
        }

        System.out.println("\nObservation & Diagnostic Notes:");
        System.out.println("  1. The vast majority (" + (100 - retentionRatePercent) + "%) of allocations died young in Eden space.");
        System.out.println("  2. If running with -Xlog:gc*, inspect the output log file to observe:");
        System.out.println("     - GC event trigger reasons (e.g. 'G1 Evacuation Pause', 'Young')");
        System.out.println("     - Memory occupancy deltas (Eden/Survivor/Tenured transitions)");
        System.out.println("     - Stop-The-World (STW) pause times");
        System.out.println("  3. Total GC Events Observed: " + totalEvents + " cycles (" + totalTimeMs + " ms)");

        // Explicit clean up of retained objects
        retainedObjects.clear();
        retainedObjects = null;

        // Machine-readable result tag
        System.out.println("\nRESULT_TAG: GC_EVENTS_COUNT=" + totalEvents);
        System.out.println("RESULT_TAG: GC_TOTAL_TIME_MS=" + totalTimeMs);
    }
}
