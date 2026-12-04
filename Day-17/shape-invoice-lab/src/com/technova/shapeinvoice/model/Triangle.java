package com.technova.shapeinvoice.model;

/**
 * Immutable triangle defined by positive base and height.
 */
public record Triangle(double base, double height) implements Shape {

    public Triangle {
        if (base <= 0 || height <= 0 || !Double.isFinite(base) || !Double.isFinite(height)) {
            throw new IllegalArgumentException(
                    "Triangle base and height must be positive finite numbers: " + base + " x " + height);
        }
    }
}
