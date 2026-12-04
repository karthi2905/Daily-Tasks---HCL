package com.technova.shapeinvoice.model;

/**
 * Immutable rectangle defined by positive width and height.
 */
public record Rectangle(double width, double height) implements Shape {

    public Rectangle {
        if (width <= 0 || height <= 0 || !Double.isFinite(width) || !Double.isFinite(height)) {
            throw new IllegalArgumentException(
                    "Rectangle dimensions must be positive finite numbers: " + width + " x " + height);
        }
    }
}
