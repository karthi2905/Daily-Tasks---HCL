package com.technova.booking.exception;

/**
 * Custom unchecked runtime exception thrown when a requested resource ID does not exist in the catalog.
 */
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceId;

    public ResourceNotFoundException(String resourceId) {
        super("Resource not found in system repository: " + resourceId);
        this.resourceId = resourceId;
    }

    public String getResourceId() {
        return resourceId;
    }
}
