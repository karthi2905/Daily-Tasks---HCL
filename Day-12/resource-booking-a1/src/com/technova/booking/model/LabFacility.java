package com.technova.booking.model;

import java.util.Objects;
import java.util.Set;

/**
 * Concrete domain model for laboratory, testing, and hardware prototyping facilities.
 * Demonstrates inheritance and restricted-access policy enforcement.
 */
public class LabFacility extends Resource {

    private final int workstations;
    private final String safetyLevel;
    private final boolean restrictedAccess;

    public LabFacility(String id, String name, String location, int capacity, double hourlyRate,
                       Set<String> amenities, int workstations, String safetyLevel, boolean restrictedAccess) {
        super(id, name, location, capacity, hourlyRate, amenities);
        if (workstations <= 0) {
            throw new IllegalArgumentException("Workstation count must be positive: " + workstations);
        }
        this.workstations = workstations;
        this.safetyLevel = Objects.requireNonNull(safetyLevel, "Safety level cannot be null");
        this.restrictedAccess = restrictedAccess;
    }

    public int getWorkstations() {
        return workstations;
    }

    public String getSafetyLevel() {
        return safetyLevel;
    }

    public boolean isRestrictedAccess() {
        return restrictedAccess;
    }

    @Override
    public double calculateCost(long hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Booking duration hours must be positive: " + hours);
        }
        // Labs include a fixed safety & calibration surcharge of 25.0 per session
        return (getHourlyRate() * hours) + 25.0;
    }

    @Override
    public boolean requiresManagerApproval() {
        // Any restricted access lab (e.g. hazardous material or high-power laser) requires manager sign-off
        return restrictedAccess;
    }
}
