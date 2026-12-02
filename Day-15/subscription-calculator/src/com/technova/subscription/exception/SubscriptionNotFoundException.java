package com.technova.subscription.exception;

/**
 * Custom domain exception thrown when a requested subscription lookup yields no match.
 */
public class SubscriptionNotFoundException extends RuntimeException {

    private final String lookupKey;

    public SubscriptionNotFoundException(String message, String lookupKey) {
        super(message);
        this.lookupKey = lookupKey;
    }

    public String getLookupKey() {
        return lookupKey;
    }
}
