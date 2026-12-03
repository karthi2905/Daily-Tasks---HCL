package com.technova.priceaggregator.exception;

/**
 * Thrown when a simulated slow supplier fails or times out while fetching a price quote.
 */
public class SupplierTimeoutException extends RuntimeException {

    private final String supplierName;

    public SupplierTimeoutException(String supplierName, String message) {
        super(message);
        this.supplierName = supplierName;
    }

    public String getSupplierName() {
        return supplierName;
    }
}
