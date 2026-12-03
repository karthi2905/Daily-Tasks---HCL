package com.technova.priceaggregator.app;

import com.technova.priceaggregator.model.AggregationResult;
import com.technova.priceaggregator.model.PriceQuote;
import com.technova.priceaggregator.service.PriceAggregatorService;
import com.technova.priceaggregator.service.SupplierClient;

import java.util.List;

/**
 * Day 16 console application comparing sequential, ExecutorService + Callable,
 * and CompletableFuture.allOf supplier price aggregation, plus exceptionally failure recovery.
 */
public class PriceAggregatorApplication {

    private static final String TARGET_SKU = "LAPTOP-PRO-16";

    public static void main(String[] args) {
        PriceAggregatorService aggregator = new PriceAggregatorService();

        // Three slow suppliers (1.2 s, 1.5 s, 1.8 s)
        List<SupplierClient> healthySuppliers = List.of(
                new SupplierClient("AlphaCloud", 1249.00, 1200L, false),
                new SupplierClient("BetaTech", 1189.50, 1500L, false),
                new SupplierClient("GammaSupply", 1215.00, 1800L, false)
        );

        // Fault-tolerance scenario: one supplier fails after 1.3 s
        List<SupplierClient> degradedSuppliers = List.of(
                new SupplierClient("AlphaCloud", 1249.00, 1200L, false),
                new SupplierClient("BetaTech", 1189.50, 1500L, false),
                new SupplierClient("GammaSupply", 1215.00, 1300L, true)
        );

        System.out.println("===========================================================================================");
        System.out.println("  DAY 16: PRICE AGGREGATOR (Sequential vs ExecutorService vs CompletableFuture.allOf)");
        System.out.println("  Target SKU: " + TARGET_SKU);
        System.out.println("===========================================================================================");

        AggregationResult sequential = aggregator.fetchSequentially(healthySuppliers, TARGET_SKU);
        printResult(sequential);

        AggregationResult executorResult = aggregator.fetchWithExecutorService(healthySuppliers, TARGET_SKU);
        printResult(executorResult);

        AggregationResult completableHealthy = aggregator.fetchWithCompletableFuture(
                healthySuppliers, TARGET_SKU, "CompletableFuture.allOf");
        printResult(completableHealthy);

        AggregationResult completableWithFailure = aggregator.fetchWithCompletableFuture(
                degradedSuppliers, TARGET_SKU, "CompletableFuture.allOf + exceptionally");
        printResult(completableWithFailure);

        printTimingComparison(List.of(sequential, executorResult, completableHealthy, completableWithFailure));
    }

    private static void printResult(AggregationResult result) {
        System.out.printf("%n--- %s (Elapsed: %d ms) ---%n", result.mode(), result.elapsedMs());
        for (PriceQuote quote : result.quotes()) {
            String priceText = quote.fallback() ? "N/A" : String.format("$%.2f", quote.price());
            System.out.printf("  %-12s | Price: %-9s | Latency: %4d ms | Status: %s%n",
                    quote.supplierName(), priceText, quote.latencyMs(), quote.note());
        }
        String bestText = result.bestValidQuote()
                .map(q -> String.format("%s at $%.2f", q.supplierName(), q.price()))
                .orElse("No valid quotes available");
        System.out.println("  Best Offer : " + bestText);
    }

    private static void printTimingComparison(List<AggregationResult> results) {
        long baselineMs = Math.max(1L, results.get(0).elapsedMs());
        System.out.println("\n===========================================================================================");
        System.out.println("  TIMING COMPARISON");
        System.out.println("===========================================================================================");
        System.out.printf("%-38s %12s %12s%n", "Execution Mode", "Elapsed (ms)", "Speedup");
        System.out.println("-------------------------------------------------------------------------------------------");
        for (AggregationResult result : results) {
            double speedup = (double) baselineMs / Math.max(1L, result.elapsedMs());
            System.out.printf("%-38s %12d %11.2fx%n", result.mode(), result.elapsedMs(), speedup);
        }
    }
}
