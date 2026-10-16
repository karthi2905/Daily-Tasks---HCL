package com.technova.memorylab.experiment;

import java.util.Objects;

/**
 * IntegerCacheExperiment
 *
 * Demonstrates the mechanics of Java's Integer Cache (Flyweight Design Pattern)
 * and highlights the dangerous pitfalls of using identity equality ({@code ==})
 * instead of logical value equality ({@code .equals()}) on wrapper objects.
 *
 * Java Language Specification (JLS §5.1.7) Mandate:
 * - If the value p being boxed is an integer literal of type byte, or a char in the
 *   range \u0000 to \u007f, or an int or short number between -128 and 127 inclusive,
 *   then let a and b be the results of any two boxing conversions of p.
 *   It is always the case that a == b.
 *
 * Architectural & Practical Implications:
 * 1. Inside Range [-128, 127]:
 *    - Calls to {@code Integer.valueOf(v)} or autoboxing (e.g., {@code Integer x = 100})
 *      return pre-allocated, cached singletons from the internal static class
 *      {@code java.lang.Integer.IntegerCache}.
 *    - Consequently, {@code ==} produces {@code true} because both references point
 *      to the exact same memory address on the heap.
 *
 * 2. Outside Guaranteed Range (e.g., 1000 or -129):
 *    - By default, {@code Integer.valueOf(1000)} invokes {@code new Integer(1000)},
 *      allocating a distinct object reference on each invocation.
 *    - Consequently, {@code ==} evaluates reference equality and returns {@code false},
 *      even though the numerical values are identical.
 *    - The upper bound can be tuned using the HotSpot flag {@code -XX:AutoBoxCacheMax=<size>}.
 *      Therefore, defensive code must NEVER rely on {@code ==} for numerical comparison.
 *
 * 3. Safe Practice:
 *    - Always use {@code .equals()}, {@code Integer.compare()}, or unboxed primitive comparison.
 */
public class IntegerCacheExperiment {

    public void run() {
        System.out.println("================================================================================");
        System.out.println(" EXPERIMENT: Integer Cache Mechanics & Reference vs Value Equality");
        System.out.println("================================================================================");

        // Section A: Within Guaranteed Cache Range (-128 to 127)
        System.out.println("\n[A] Values WITHIN Guaranteed Cache Range [-128, 127]:");
        System.out.println("--------------------------------------------------------------------------------");
        testComparison(100, "100 (Common value inside cache)");
        testComparison(0, "0 (Zero boundary)");
        testComparison(-128, "-128 (Lower cache boundary)");
        testComparison(127, "127 (Upper cache boundary)");

        // Section B: Outside Guaranteed Cache Range
        System.out.println("\n[B] Values OUTSIDE Guaranteed Cache Range (< -128 or > 127):");
        System.out.println("--------------------------------------------------------------------------------");
        testComparison(1000, "1000 (Above standard cache ceiling)");
        testComparison(128, "128 (First integer beyond upper default bound)");
        testComparison(-129, "-129 (First integer below lower default bound)");

        // Section C: Best Practices and Safe Numerical Comparison
        System.out.println("\n[C] Safe & Idiomatic Value Comparison Demonstration:");
        System.out.println("--------------------------------------------------------------------------------");
        demonstrateSafeComparisons(1000, 1000);

        System.out.println("\nSummary Guidelines:");
        System.out.println("  1. NEVER use '==' to compare wrapper objects (Integer, Long, Short, Byte, Character).");
        System.out.println("  2. '==' tests object reference identity (same memory address on heap).");
        System.out.println("  3. '.equals()' tests semantic value equality by checking integer value.");
        System.out.println("  4. While -XX:AutoBoxCacheMax can tune the upper bound, relying on caching");
        System.out.println("     for logic creates subtle, environment-dependent bugs that pass in test and fail in prod.");
    }

    private void testComparison(int rawValue, String description) {
        // Explicitly create two separately boxed references via Integer.valueOf()
        Integer first = Integer.valueOf(rawValue);
        Integer second = Integer.valueOf(rawValue);

        boolean referenceEqual = (first == second);
        boolean valueEqual = first.equals(second);
        int hashFirst = System.identityHashCode(first);
        int hashSecond = System.identityHashCode(second);

        System.out.printf(" Target: %-38s (value: %d)%n", description, rawValue);
        System.out.println("   - first  (identityHashCode): @" + Integer.toHexString(hashFirst));
        System.out.println("   - second (identityHashCode): @" + Integer.toHexString(hashSecond));
        System.out.println("   - Reference Equality (first == second)    : " + (referenceEqual ? "TRUE  [SAME INSTANCE]" : "FALSE [DISTINCT INSTANCES]"));
        System.out.println("   - Value Equality     (first.equals(second)): " + (valueEqual ? "TRUE  [EQUAL VALUES]" : "FALSE [UNEQUAL VALUES]"));

        if (referenceEqual) {
            System.out.println("   -> Explanation: Reused singleton from Integer.IntegerCache.");
        } else {
            System.out.println("   -> Explanation: Distinct heap allocation. '==' fails despite identical numeric value!");
        }
        System.out.println();
    }

    private void demonstrateSafeComparisons(int val1, int val2) {
        Integer a = Integer.valueOf(val1);
        Integer b = Integer.valueOf(val2);

        System.out.println(" Comparing two separately boxed Integers with value " + val1 + ":");
        System.out.println("   - WRONG (Identity comparison)        : (a == b)                 -> " + (a == b) + "  (BUG HAZARD!)");
        System.out.println("   - SAFE  (Method equals)             : a.equals(b)              -> " + a.equals(b));
        System.out.println("   - SAFE  (Null-safe Objects.equals)  : Objects.equals(a, b)     -> " + Objects.equals(a, b));
        System.out.println("   - SAFE  (Unboxed primitive equality): (a.intValue() == b.intValue()) -> " + (a.intValue() == b.intValue()));
        System.out.println("   - SAFE  (Integer.compare)           : (Integer.compare(a, b) == 0) -> " + (Integer.compare(a, b) == 0));
    }

    public static void main(String[] args) {
        IntegerCacheExperiment experiment = new IntegerCacheExperiment();
        experiment.run();
    }
}
