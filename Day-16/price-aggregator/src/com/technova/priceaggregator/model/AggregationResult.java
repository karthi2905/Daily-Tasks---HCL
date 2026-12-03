package com.technova.priceaggregator.model;

import java.util.List;
import java.util.Optional;

/**
 * Aggregated result from querying multiple suppliers, including elapsed execution time.
 */
public record AggregationResult(
        String mode,
        List<PriceQuote> quotes,
        Optional<PriceQuote> bestValidQuote,
        long elapsedMs
) {
}
