package com.technova.memorylab.experiment;

/**
 * StackOverflowExperiment
 *
 * Demonstrates the mechanics of JVM call stack frame consumption leading to
 * {@link StackOverflowError}.
 *
 * The call stack in Java stores local variables, operand stacks, and frame data
 * for active method invocations. When infinite or deeply nested recursion exhausts
 * the memory allocated to the thread's call stack (governed by the JVM flag -Xss),
 * the HotSpot execution engine throws a java.lang.StackOverflowError.
 *
 * Key Observations:
 * - Recursion depth varies across JVM implementations, operating systems, and architectures.
 * - 64-bit JVMs consume larger stack frame sizes (8-byte references and return addresses)
 *   compared to 32-bit JVMs.
 * - JIT compilation (C1/C2 tiers) can optimize frame layouts, altering depth over time.
 * - Doubling -Xss does NOT strictly double recursion depth because the runtime environment,
 *   initial thread setup, security frames, and OS guard pages occupy baseline stack overhead.
 */
public class StackOverflowExperiment {

    // Volatile counter to ensure visibility across memory barriers without compiler dead-code elimination
    private static volatile long currentDepth = 0;
    private static volatile long deepestObservedDepth = 0;

    /**
     * Recursive method designed to consume stack frames with minimal local overhead.
     * We pass the depth as a primitive long parameter to guarantee each invocation
     * allocates a stack frame containing local variable slots and return pointer.
     *
     * @param depth current invocation depth
     */
    public void recursiveCall(long depth) {
        currentDepth = depth;
        deepestObservedDepth = depth;
        // Tail-call recursion is not eliminated in standard Java bytecode,
        // ensuring an invocation frame is pushed on every call.
        recursiveCall(depth + 1);
    }

    /**
     * Executes the stack overflow experiment safely by catching the Error
     * at the outermost boundary and reporting the maximum recursion depth reached.
     *
     * @return the maximum depth observed before StackOverflowError
     */
    public long run() {
        currentDepth = 0;
        deepestObservedDepth = 0;

        System.out.println("================================================================================");
        System.out.println(" EXPERIMENT: StackOverflowError - Call Stack Exhaustion");
        System.out.println("================================================================================");
        System.out.println(" Thread Name: " + Thread.currentThread().getName());
        System.out.println(" Thread Priority: " + Thread.currentThread().getPriority());
        System.out.println(" Thread State: " + Thread.currentThread().getState());
        System.out.println(" Starting recursive descent...");

        long startTime = System.currentTimeMillis();

        try {
            recursiveCall(1);
        } catch (StackOverflowError soe) {
            long duration = System.currentTimeMillis() - startTime;
            long finalDepth = deepestObservedDepth;

            System.out.println("\n[!] StackOverflowError caught at boundary!");
            System.out.println("    - Observed Recursion Depth : " + finalDepth + " frames");
            System.out.println("    - Elapsed Time             : " + duration + " ms");
            System.out.println("    - Thread Status            : Call stack unwound successfully");
            System.out.println("\nArchitectural Context:");
            System.out.println("    Each recursive invocation pushed a new stack frame containing:");
            System.out.println("      1. Return address / bytecode program counter (PC)");
            System.out.println("      2. Local variables slot (primitive 'depth' parameter: 8 bytes on x64)");
            System.out.println("      3. Frame header, operand stack slots, and dynamic linking references");
            System.out.println("    Total recursion depth is bounded by thread stack size (-Xss) minus");
            System.out.println("    operating system guard pages (yellow/red zones) and JVM runtime frames.");

            return finalDepth;
        }

        return 0;
    }

    /**
     * Standalone main method allowing direct JVM launches with different -Xss flags.
     * Example:
     *   java -Xss256k com.technova.memorylab.experiment.StackOverflowExperiment
     *   java -Xss512k com.technova.memorylab.experiment.StackOverflowExperiment
     *   java -Xss1m   com.technova.memorylab.experiment.StackOverflowExperiment
     */
    public static void main(String[] args) {
        StackOverflowExperiment experiment = new StackOverflowExperiment();
        long depth = experiment.run();
        // Machine-readable result tag for automated test scripts and CSV logging
        System.out.println("\nRESULT_TAG: STACK_DEPTH=" + depth);
    }
}
