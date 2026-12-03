package com.technova.priceaggregator.service;

import com.technova.priceaggregator.model.AggregationResult;
import com.technova.priceaggregator.model.PriceQuote;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Aggregates supplier price quotes sequentially, via {@link ExecutorService} + {@link Callable},
 * and via {@link CompletableFuture#allOf} with {@code exceptionally} fallback recovery.
 */
public class PriceAggregatorService {

    public AggregationResult fetchSequentially(List<SupplierClient> suppliers, String productSku) {
        validateInputs(suppliers, productSku);
        long startNs = System.nanoTime();

        List<PriceQuote> quotes = new ArrayList<>(suppliers.size());
        for (SupplierClient supplier : suppliers) {
            quotes.add(supplier.fetchQuote(productSku));
        }

        long elapsedMs = elapsedMsSince(startNs);
        return new AggregationResult(
                "Sequential",
                List.copyOf(quotes),
                findBestValidQuote(quotes),
                elapsedMs
        );
    }

    public AggregationResult fetchWithExecutorService(List<SupplierClient> suppliers, String productSku) {
        validateInputs(suppliers, productSku);
        long startNs = System.nanoTime();

        ExecutorService executor = Executors.newFixedThreadPool(suppliers.size());
        try {
            List<Future<PriceQuote>> futures = new ArrayList<>(suppliers.size());
            for (SupplierClient supplier : suppliers) {
                Callable<PriceQuote> task = () -> supplier.fetchQuote(productSku);
                futures.add(executor.submit(task));
            }

            List<PriceQuote> quotes = new ArrayList<>(suppliers.size());
            for (Future<PriceQuote> future : futures) {
                quotes.add(future.get());
            }

            long elapsedMs = elapsedMsSince(startNs);
            return new AggregationResult(
                    "ExecutorService + Callable",
                    List.copyOf(quotes),
                    findBestValidQuote(quotes),
                    elapsedMs
            );
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while aggregating quotes with ExecutorService", ex);
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            if (cause instanceof RuntimeException runtimeEx) {
                throw runtimeEx;
            }
            throw new IllegalStateException("Failed to fetch supplier quote", cause);
        } finally {
            shutdownExecutor(executor);
        }
    }

    public AggregationResult fetchWithCompletableFuture(
            List<SupplierClient> suppliers,
            String productSku,
            String modeLabel
    ) {
        validateInputs(suppliers, productSku);
        long startNs = System.nanoTime();

        ExecutorService executor = Executors.newFixedThreadPool(suppliers.size());
        try {
            List<CompletableFuture<PriceQuote>> futures = suppliers.stream()
                    .map(supplier -> CompletableFuture
                            .supplyAsync(() -> supplier.fetchQuote(productSku), executor)
                            .exceptionally(ex -> PriceQuote.fallback(
                                    supplier.getName(),
                                    productSku,
                                    supplier.getLatencyMs(),
                                    "FALLBACK (" + unwrapMessage(ex) + ")"
                            )))
                    .toList();

            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

            List<PriceQuote> quotes = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            long elapsedMs = elapsedMsSince(startNs);
            return new AggregationResult(
                    modeLabel,
                    quotes,
                    findBestValidQuote(quotes),
                    elapsedMs
            );
        } finally {
            shutdownExecutor(executor);
        }
    }

    private Optional<PriceQuote> findBestValidQuote(List<PriceQuote> quotes) {
        return quotes.stream()
                .filter(quote -> !quote.fallback())
                .min(Comparator.comparingDouble(PriceQuote::price));
    }

    private static void validateInputs(List<SupplierClient> suppliers, String productSku) {
        Objects.requireNonNull(suppliers, "Suppliers list must not be null");
        if (suppliers.isEmpty()) {
            throw new IllegalArgumentException("At least one supplier is required");
        }
        if (productSku == null || productSku.isBlank()) {
            throw new IllegalArgumentException("Product SKU must not be blank");
        }
    }

    private static long elapsedMsSince(long startNs) {
        return (System.nanoTime() - startNs) / 1_000_000L;
    }

    private static String unwrapMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current instanceof CompletionException || current instanceof ExecutionException) {
            if (current.getCause() == null) {
                break;
            }
            current = current.getCause();
        }
        return current.getMessage() != null ? current.getMessage() : current.getClass().getSimpleName();
    }

    private static void shutdownExecutor(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException ex) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
