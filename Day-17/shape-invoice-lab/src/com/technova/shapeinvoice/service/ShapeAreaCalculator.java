package com.technova.shapeinvoice.service;

import com.technova.shapeinvoice.model.Circle;
import com.technova.shapeinvoice.model.Rectangle;
import com.technova.shapeinvoice.model.Shape;
import com.technova.shapeinvoice.model.Triangle;

import java.util.List;
import java.util.Objects;

/**
 * Computes areas and human-readable descriptions via exhaustive Java 21
 * pattern-matching {@code switch} expressions over the sealed {@link Shape} hierarchy.
 */
public class ShapeAreaCalculator {

    public double computeArea(Shape shape) {
        Objects.requireNonNull(shape, "Shape must not be null");
        return switch (shape) {
            case Circle(double r) -> Math.PI * r * r;
            case Rectangle(double w, double h) -> w * h;
            case Triangle(double b, double h) -> 0.5 * b * h;
        };
    }

    public String describe(Shape shape) {
        Objects.requireNonNull(shape, "Shape must not be null");
        return switch (shape) {
            case Circle(double r) -> "Circle (r=%.2f)".formatted(r);
            case Rectangle(double w, double h) -> "Rectangle (%.2f x %.2f)".formatted(w, h);
            case Triangle(double b, double h) -> "Triangle (b=%.2f, h=%.2f)".formatted(b, h);
        };
    }

    public double computeTotalArea(List<Shape> shapes) {
        Objects.requireNonNull(shapes, "Shapes list must not be null");
        return shapes.stream()
                .mapToDouble(this::computeArea)
                .sum();
    }
}
