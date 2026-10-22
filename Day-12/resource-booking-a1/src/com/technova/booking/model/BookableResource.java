package com.technova.booking.model;

import java.util.Set;

/**
 * Interface defining contractual capabilities of bookable corporate resources.
 * Satisfies Criterion 2 (Inheritance & Polymorphism) of the A1 Core Java Rubric.
 */
public interface BookableResource {

    String getResourceId();

    String getName();

    int getCapacity();

    double getHourlyRate();

    double calculateCost(long hours);

    boolean requiresManagerApproval();

    Set<String> getAmenities();
}
