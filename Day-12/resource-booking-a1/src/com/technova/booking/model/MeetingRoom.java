package com.technova.booking.model;

import java.util.Objects;
import java.util.Set;

/**
 * Concrete domain model for meeting and conference spaces.
 * Demonstrates inheritance and polymorphic billing logic.
 */
public class MeetingRoom extends Resource {

    private final RoomType roomType;
    private final boolean hasVideoConference;
    private final boolean hasWhiteboard;

    public MeetingRoom(String id, String name, String location, int capacity, double hourlyRate,
                       Set<String> amenities, RoomType roomType, boolean hasVideoConference, boolean hasWhiteboard) {
        super(id, name, location, capacity, hourlyRate, amenities);
        this.roomType = Objects.requireNonNull(roomType, "Room type cannot be null");
        this.hasVideoConference = hasVideoConference;
        this.hasWhiteboard = hasWhiteboard;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public boolean hasVideoConference() {
        return hasVideoConference;
    }

    public boolean hasWhiteboard() {
        return hasWhiteboard;
    }

    @Override
    public double calculateCost(long hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Booking duration hours must be positive: " + hours);
        }
        double baseCost = getHourlyRate() * hours;
        // Boardrooms have a 15% executive facility service charge
        if (roomType == RoomType.EXECUTIVE_BOARDROOM) {
            return baseCost * 1.15;
        }
        return baseCost;
    }

    @Override
    public boolean requiresManagerApproval() {
        // High-capacity or executive boardrooms require manager sign-off
        return roomType == RoomType.EXECUTIVE_BOARDROOM || getCapacity() >= 20;
    }
}
