package com.technova.priceaggregator.service;

import com.technova.priceaggregator.exception.SupplierTimeoutException;
import com.technova.priceaggregator.model.PriceQuote;

import java.util.Objects;

/**
 * Simulated remote supplier client that sleeps for a configured latency (1-2 s in production demo)
 * and optionally throws {@link SupplierTimeoutException}.
 */
public class SupplierClient {

    private final String name;
    private final double quotedPrice;
    private final long latencyMs;
    private final boolean shouldFail;

    public SupplierClient(String name, double quotedPrice, long latencyMs, boolean shouldFail) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Supplier name must not be blank");
        }
        if (quotedPrice < 0) {
            throw new IllegalArgumentException("Quoted price cannot be negative: " + quotedPrice);
        }
        if (latencyMs < 0) {
            throw new IllegalArgumentException("Latency cannot be negative: " + latencyMs);
        }
        this.name = name.trim();
        this.quotedPrice = quotedPrice;
        this.latencyMs = latencyMs;
        this.shouldFail = shouldFail;
    }

    public String getName() {
        return name;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public boolean isShouldFail() {
        return shouldFail;
    }

    public PriceQuote fetchQuote(String productSku) {
        Objects.requireNonNull(productSku, "Product SKU must not be null");
        long startedNs = System.nanoTime();
        try {
            Thread.sleep(latencyMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while querying supplier " + name, ex);
        }
        long actualMs = (System.nanoTime() - startedNs) / 1_000_000L;

        if (shouldFail) {
            throw new SupplierTimeoutException(
                    name,
                    "Supplier " + name + " timed out after " + actualMs + " ms"
            );
        }
        return PriceQuote.valid(name, productSku, quotedPrice, actualMs);
    }
}
