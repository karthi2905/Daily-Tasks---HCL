package com.technova.booking.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract domain model representing physical company resources.
 * Encapsulates identifier, location, capacity, hourly rate, and unique amenity set.
 */
public abstract class Resource extends BaseEntity<String> implements BookableResource {

    private final String name;
    private final String location;
    private final int capacity;
    private final double hourlyRate;
    private final Set<String> amenities;

    protected Resource(String id, String name, String location, int capacity, double hourlyRate, Set<String> amenities) {
        super(id);
        Objects.requireNonNull(name, "Resource name cannot be null");
        Objects.requireNonNull(location, "Resource location cannot be null");
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource name cannot be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Resource capacity must be strictly positive: " + capacity);
        }
        if (hourlyRate < 0.0) {
            throw new IllegalArgumentException("Hourly rate cannot be negative: " + hourlyRate);
        }

        this.name = name.trim();
        this.location = location.trim();
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
        this.amenities = amenities != null ? new HashSet<>(amenities) : new HashSet<>();
    }

    @Override
    public String getResourceId() {
        return getId();
    }

    @Override
    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public double getHourlyRate() {
        return hourlyRate;
    }

    @Override
    public Set<String> getAmenities() {
        return Collections.unmodifiableSet(amenities);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s, name='%s', location='%s', capacity=%d, rate=%.2f/hr]",
                getClass().getSimpleName(), getId(), name, location, capacity, hourlyRate);
    }
}
