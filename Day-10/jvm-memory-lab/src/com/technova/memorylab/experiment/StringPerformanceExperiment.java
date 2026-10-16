package com.technova.memorylab.experiment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * StringPerformanceExperiment
 *
 * Demonstrates the dramatic performance divergence between repeated immutable
 * String concatenation ({@code +=}) and mutable {@link StringBuilder} inside loops.
 *
 * Theoretical Background:
 * 1. String Immutability & O(N^2) Complexity:
 *    - Java String objects are immutable.
 *    - In a loop, {@code str += fragment} cannot mutate the existing string in place.
 *    - Even with Java 9+ invokedynamic (StringConcatFactory.makeConcatWithConstants),
 *      the compiler cannot hoist the concatenation state across arbitrary loop boundaries.
 *    - On each loop iteration i, a new backing array of size (current_length + fragment_length)
 *      must be allocated on the heap, copying all prior bytes.
 *    - Total characters copied for N iterations: 1 + 2 + 3 + ... + N = O(N^2).
 *    - Generates enormous garbage churn in the Young Generation (Eden space).
 *
 * 2. StringBuilder & Amortized O(N) Complexity:
 *    - Maintains an internal mutable byte/char buffer that grows geometrically (typically 2x + 2).
 *    - Reallocation and copying occur only log2(N) times.
 *    - Total character copies across N appends is O(N).
 *    - Minimizes GC pressure and maximizes CPU cache locality.
 *
 * Note: This is an educational microbenchmark designed to illustrate algorithmic
 * memory and CPU complexity, not a replacement for a rigorous JMH (Java Microbenchmark Harness) harness.
 */
public class StringPerformanceExperiment {

    public static final int DEFAULT_ITERATIONS = 20000;
    public static final int DEFAULT_TRIALS = 5;
    public static final int WARMUP_ITERATIONS = 2000;

    // Sink variable to prevent HotSpot dead-code elimination (JIT compiler optimization)
    public static volatile int blackHole = 0;

    /**
     * Holds summary metrics for an experiment run.
     */
    public static class BenchmarkResult {
        public final String name;
        public final int iterations;
        public final long[] trialTimesMs;
        public final double averageMs;
        public final double medianMs;
        public final int finalLength;
        public final int finalHashCode;

        public BenchmarkResult(String name, int iterations, long[] trialTimesMs, int finalLength, int finalHashCode) {
            this.name = name;
            this.iterations = iterations;
            this.trialTimesMs = trialTimesMs;
            this.finalLength = finalLength;
            this.finalHashCode = finalHashCode;

            long sum = 0;
            for (long t : trialTimesMs) {
                sum += t;
            }
            this.averageMs = (double) sum / trialTimesMs.length;

            long[] sorted = Arrays.copyOf(trialTimesMs, trialTimesMs.length);
            Arrays.sort(sorted);
            if (sorted.length % 2 == 0) {
                this.medianMs = (sorted[sorted.length / 2 - 1] + sorted[sorted.length / 2]) / 2.0;
            } else {
                this.medianMs = sorted[sorted.length / 2];
            }
        }
    }

    /**
     * Builds test fragment tokens.
     */
    private static List<String> generateFragments(int count) {
        List<String> fragments = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            fragments.add("token_" + (i % 50) + ",");
        }
        return fragments;
    }

    /**
     * Executes repeated concatenation using String +=.
     */
    public String concatenateWithStringPlus(List<String> fragments) {
        String result = "";
        for (String frag : fragments) {
            result += frag;
        }
        return result;
    }

    /**
     * Executes repeated concatenation using StringBuilder.
     */
    public String concatenateWithStringBuilder(List<String> fragments) {
        StringBuilder sb = new StringBuilder();
        for (String frag : fragments) {
            sb.append(frag);
        }
        return sb.toString();
    }

    /**
     * Runs warm-up iterations to ensure HotSpot C1/C2 JIT compilers have triggered.
     */
    private void performWarmup(List<String> warmupFragments) {
        System.out.println(" Warming up JVM JIT compiler with " + warmupFragments.size() + " iterations...");
        String s1 = concatenateWithStringPlus(warmupFragments);
        String s2 = concatenateWithStringBuilder(warmupFragments);
        blackHole += (s1.length() ^ s2.length());
        System.out.println(" Warm-up complete. Starting timed trials.\n");
    }

    /**
     * Runs the comparative experiment with the specified iteration count and trial count.
     */
    public void run(int iterations, int trials) {
        System.out.println("================================================================================");
        System.out.println(" EXPERIMENT: String Concatenation vs StringBuilder Performance");
        System.out.println("================================================================================");
        System.out.println(" Configured Iterations : " + iterations + " tokens");
        System.out.println(" Number of Trials      : " + trials);
        System.out.println(" Input Data Token Pool : 50 cyclical tokens (e.g., 'token_0,', 'token_1,')\n");

        List<String> warmupFragments = generateFragments(WARMUP_ITERATIONS);
        performWarmup(warmupFragments);

        List<String> fragments = generateFragments(iterations);

        // Verification pass to guarantee functional equivalence before timing
        String testStr = concatenateWithStringPlus(fragments.subList(0, Math.min(iterations, 1000)));
        String testSb = concatenateWithStringBuilder(fragments.subList(0, Math.min(iterations, 1000)));
        if (!testStr.equals(testSb)) {
            throw new IllegalStateException("Verification failed: String += and StringBuilder outputs are NOT equal!");
        }

        long[] stringPlusTimes = new long[trials];
        int finalStrLen = 0;
        int finalStrHash = 0;

        long[] stringBuilderTimes = new long[trials];
        int finalSbLen = 0;
        int finalSbHash = 0;

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf(" %-10s | %-16s | %-16s | %-12s%n", "Trial #", "String += (ms)", "StringBuilder (ms)", "Speedup");
        System.out.println("--------------------------------------------------------------------------------");

        for (int t = 0; t < trials; t++) {
            // Measure String +=
            long startStr = System.nanoTime();
            String resStr = concatenateWithStringPlus(fragments);
            long endStr = System.nanoTime();
            long timeStrMs = (endStr - startStr) / 1_000_000;
            stringPlusTimes[t] = timeStrMs;
            finalStrLen = resStr.length();
            finalStrHash = resStr.hashCode();
            blackHole += finalStrLen;

            // Measure StringBuilder
            long startSb = System.nanoTime();
            String resSb = concatenateWithStringBuilder(fragments);
            long endSb = System.nanoTime();
            long timeSbMs = (endSb - startSb) / 1_000_000;
            stringBuilderTimes[t] = timeSbMs;
            finalSbLen = resSb.length();
            finalSbHash = resSb.hashCode();
            blackHole += finalSbLen;

            double ratio = (timeSbMs > 0) ? (double) timeStrMs / timeSbMs : (double) timeStrMs;
            System.out.printf(" Trial %-4d | %12d ms   | %12d ms   | %10.1fx%n", (t + 1), timeStrMs, timeSbMs, ratio);
        }
        System.out.println("--------------------------------------------------------------------------------");

        // Verify full outputs matched across entire iterations
        if (finalStrLen != finalSbLen || finalStrHash != finalSbHash) {
            throw new IllegalStateException("Final output content mismatch between String and StringBuilder!");
        }

        BenchmarkResult strResult = new BenchmarkResult("String +=", iterations, stringPlusTimes, finalStrLen, finalStrHash);
        BenchmarkResult sbResult = new BenchmarkResult("StringBuilder", iterations, stringBuilderTimes, finalSbLen, finalSbHash);

        double avgSpeedup = sbResult.averageMs > 0 ? strResult.averageMs / sbResult.averageMs : strResult.averageMs;
        double medSpeedup = sbResult.medianMs > 0 ? strResult.medianMs / sbResult.medianMs : strResult.medianMs;

        System.out.println("\nSummary Statistics:");
        System.out.println("  1. String += (Repeated Concatenation):");
        System.out.printf("     - Average Time : %.2f ms%n", strResult.averageMs);
        System.out.printf("     - Median Time  : %.2f ms%n", strResult.medianMs);
        System.out.println("     - Character Length: " + strResult.finalLength + " chars");

        System.out.println("  2. StringBuilder (Mutable Buffer Appending):");
        System.out.printf("     - Average Time : %.2f ms%n", sbResult.averageMs);
        System.out.printf("     - Median Time  : %.2f ms%n", sbResult.medianMs);
        System.out.println("     - Character Length: " + sbResult.finalLength + " chars");

        System.out.printf("\nPerformance Advantage of StringBuilder: %.1fx faster on average (%.1fx median)%n",
                avgSpeedup, medSpeedup);

        System.out.println("\nArchitectural Conclusion:");
        System.out.println("  - String += in loops scales quadratically O(N^2) due to continuous array re-allocation");
        System.out.println("    and copying, placing heavy memory pressure on Eden GC spaces.");
        System.out.println("  - StringBuilder scales in amortized O(N) time with minimal object churn.");
        System.out.println("  - Content Equivalence Verified: Yes (Length=" + finalStrLen + ", HashCode=" + finalStrHash + ")");

        // Machine-readable result tags
        System.out.println("\nRESULT_TAG: STRING_PLUS_AVG_MS=" + strResult.averageMs);
        System.out.println("RESULT_TAG: STRING_BUILDER_AVG_MS=" + sbResult.averageMs);
        System.out.printf("RESULT_TAG: SPEEDUP_FACTOR=%.1fx%n", avgSpeedup);
    }

    public static void main(String[] args) {
        int iterations = DEFAULT_ITERATIONS;
        int trials = DEFAULT_TRIALS;

        if (args.length >= 1) {
            try {
                iterations = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Warning: Invalid iterations argument '" + args[0] + "'. Using default: " + DEFAULT_ITERATIONS);
            }
        }
        if (args.length >= 2) {
            try {
                trials = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Warning: Invalid trials argument '" + args[1] + "'. Using default: " + DEFAULT_TRIALS);
            }
        }

        StringPerformanceExperiment experiment = new StringPerformanceExperiment();
        experiment.run(iterations, trials);
    }
}
