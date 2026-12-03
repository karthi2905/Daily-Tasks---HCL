package com.technova.priceaggregator;

import com.technova.priceaggregator.exception.SupplierTimeoutException;
import com.technova.priceaggregator.model.AggregationResult;
import com.technova.priceaggregator.model.PriceQuote;
import com.technova.priceaggregator.service.PriceAggregatorService;
import com.technova.priceaggregator.service.SupplierClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PriceAggregatorTest {

    private PriceAggregatorService aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new PriceAggregatorService();
    }

    @Test
    void sequentialAndConcurrentModesAgreeAndConcurrentIsFaster() {
        List<SupplierClient> suppliers = List.of(
                new SupplierClient("AlphaCloud", 1249.00, 300L, false),
                new SupplierClient("BetaTech", 1189.50, 350L, false),
                new SupplierClient("GammaSupply", 1215.00, 400L, false)
        );

        AggregationResult seq = aggregator.fetchSequentially(suppliers, "SKU-1");
        AggregationResult exec = aggregator.fetchWithExecutorService(suppliers, "SKU-1");
        AggregationResult cf = aggregator.fetchWithCompletableFuture(suppliers, "SKU-1", "CompletableFuture.allOf");

        assertEquals(3, seq.quotes().size());
        assertEquals(3, exec.quotes().size());
        assertEquals(3, cf.quotes().size());

        assertEquals("BetaTech", seq.bestValidQuote().orElseThrow().supplierName());
        assertEquals("BetaTech", exec.bestValidQuote().orElseThrow().supplierName());
        assertEquals("BetaTech", cf.bestValidQuote().orElseThrow().supplierName());
        assertEquals(1189.50, cf.bestValidQuote().orElseThrow().price(), 0.001);

        // Sequential sums ~1050ms; concurrent modes run in ~400ms
        assertTrue(seq.elapsedMs() >= 900L, "Sequential should sum supplier sleeps: " + seq.elapsedMs());
        assertTrue(exec.elapsedMs() < seq.elapsedMs(), "ExecutorService should be faster than sequential");
        assertTrue(cf.elapsedMs() < seq.elapsedMs(), "CompletableFuture.allOf should be faster than sequential");
    }

    @Test
    void completableFutureHandlesSingleSupplierFailureWithExceptionally() {
        List<SupplierClient> suppliers = List.of(
                new SupplierClient("AlphaCloud", 1249.00, 50L, false),
                new SupplierClient("BetaTech", 1189.50, 50L, false),
                new SupplierClient("GammaSupply", 1215.00, 50L, true)
        );

        AggregationResult result = aggregator.fetchWithCompletableFuture(
                suppliers, "SKU-2", "CompletableFuture.allOf + exceptionally");

        assertEquals(3, result.quotes().size());
        long validCount = result.quotes().stream().filter(q -> !q.fallback()).count();
        long fallbackCount = result.quotes().stream().filter(PriceQuote::fallback).count();

        assertEquals(2L, validCount);
        assertEquals(1L, fallbackCount);

        PriceQuote failedQuote = result.quotes().stream()
                .filter(PriceQuote::fallback)
                .findFirst()
                .orElseThrow();
        assertEquals("GammaSupply", failedQuote.supplierName());
        assertTrue(failedQuote.note().contains("FALLBACK"));

        assertTrue(result.bestValidQuote().isPresent());
        assertEquals("BetaTech", result.bestValidQuote().get().supplierName());
    }

    @Test
    void sequentialAndExecutorPropagateFailureWithoutFallback() {
        List<SupplierClient> suppliers = List.of(
                new SupplierClient("AlphaCloud", 1249.00, 20L, false),
                new SupplierClient("GammaSupply", 1215.00, 20L, true)
        );

        assertThrows(SupplierTimeoutException.class, () -> aggregator.fetchSequentially(suppliers, "SKU-3"));
        assertThrows(SupplierTimeoutException.class, () -> aggregator.fetchWithExecutorService(suppliers, "SKU-3"));
    }

    @Test
    void returnsEmptyBestQuoteWhenAllSuppliersFailInCompletableFuture() {
        List<SupplierClient> suppliers = List.of(
                new SupplierClient("AlphaCloud", 1249.00, 20L, true),
                new SupplierClient("BetaTech", 1189.50, 20L, true)
        );

        AggregationResult result = aggregator.fetchWithCompletableFuture(suppliers, "SKU-4", "All Failing");

        assertEquals(2, result.quotes().size());
        assertTrue(result.quotes().stream().allMatch(PriceQuote::fallback));
        assertFalse(result.bestValidQuote().isPresent());
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> new SupplierClient(" ", 100.0, 10L, false));
        assertThrows(IllegalArgumentException.class, () -> new SupplierClient("Alpha", -1.0, 10L, false));
        assertThrows(IllegalArgumentException.class, () -> new SupplierClient("Alpha", 100.0, -5L, false));
        assertThrows(IllegalArgumentException.class, () -> aggregator.fetchSequentially(List.of(), "SKU-5"));
    }
}
