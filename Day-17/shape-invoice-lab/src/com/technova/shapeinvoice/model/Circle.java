package com.technova.shapeinvoice.model;

/**
 * Immutable circle defined by a positive radius.
 */
public record Circle(double radius) implements Shape {

    public Circle {
        if (radius <= 0 || !Double.isFinite(radius)) {
            throw new IllegalArgumentException("Circle radius must be a positive finite number: " + radius);
        }
    }
}
