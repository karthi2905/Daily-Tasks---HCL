package com.technova.booking.model;

public enum ApprovalPriority {
    LOW(1),
    NORMAL(2),
    HIGH(3),
    URGENT(4);

    private final int weight;

    ApprovalPriority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
