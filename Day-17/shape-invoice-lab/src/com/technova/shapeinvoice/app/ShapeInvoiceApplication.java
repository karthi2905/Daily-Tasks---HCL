package com.technova.shapeinvoice.app;

import com.technova.shapeinvoice.model.Circle;
import com.technova.shapeinvoice.model.Rectangle;
import com.technova.shapeinvoice.model.Shape;
import com.technova.shapeinvoice.model.Triangle;
import com.technova.shapeinvoice.service.InputSanitizer;
import com.technova.shapeinvoice.service.InvoiceEmailFormatter;
import com.technova.shapeinvoice.service.ShapeAreaCalculator;

import java.util.List;

/**
 * Day 17 console application demonstrating:
 * 1. Sealed Shape interface & record implementations with exhaustive pattern-matching switch
 * 2. Invoice email template rendered as a Java Text Block
 * 3. UnsupportedOperationException on immutable List.of(...)
 * 4. Cleaning user input with String.strip() and String.isBlank()
 */
public class ShapeInvoiceApplication {

    public static void main(String[] args) {
        ShapeAreaCalculator calculator = new ShapeAreaCalculator();
        InputSanitizer sanitizer = new InputSanitizer();
        InvoiceEmailFormatter formatter = new InvoiceEmailFormatter(calculator, sanitizer);

        // Immutable collection created with List.of
        List<Shape> shapes = List.of(
                new Circle(5.0),
                new Rectangle(4.0, 6.0),
                new Triangle(6.0, 4.0)
        );

        System.out.println("=======================================================================");
        System.out.println("  DAY 17: SHAPE & INVOICE LAB (Sealed Types, Switch, Text Block & List.of)");
        System.out.println("=======================================================================");

        System.out.println("\n=== 1. Sealed Shape & Exhaustive Pattern-Matching Switch ===");
        for (Shape shape : shapes) {
            System.out.printf("  %-28s -> Area = %.2f%n",
                    calculator.describe(shape), calculator.computeArea(shape));
        }

        System.out.println("\n=== 2. User Input Cleaning (strip() & isBlank()) ===");
        String rawCustomer = "\u2003  Aarav Sharma \t\n";
        String rawEmail = "   aarav.sharma@technova.io   ";
        String rawBlankNote = "  \u2003 \n ";
        List<String> rawTags = java.util.Arrays.asList("  Priority ", "   ", "\u2003Fragile\t", null, "");

        System.out.println("Cleaned name  : \"" + sanitizer.cleanRequiredText(rawCustomer, "Name") + "\"");
        System.out.println("Cleaned email : \"" + sanitizer.cleanRequiredText(rawEmail, "Email") + "\"");
        System.out.println("Blank note fallback : \"" + sanitizer.cleanOptionalText(rawBlankNote, "Standard dispatch") + "\"");
        System.out.println("Cleaned tags  : " + sanitizer.cleanNonBlankEntries(rawTags));

        System.out.println("\n=== 3. Unmodifiable List.of() UnsupportedOperationException ===");
        try {
            shapes.add(new Circle(2.0));
        } catch (UnsupportedOperationException ex) {
            System.out.println("Caught expected " + ex.getClass().getSimpleName()
                    + " when calling add() on List.of(...)");
        }
        try {
            shapes.remove(0);
        } catch (UnsupportedOperationException ex) {
            System.out.println("Caught expected " + ex.getClass().getSimpleName()
                    + " when calling remove() on List.of(...)");
        }

        System.out.println("\n=== 4. Text-Block Invoice Email Template ===");
        String email = formatter.formatInvoiceEmail(
                "  INV-2026-017  ",
                rawCustomer,
                rawEmail,
                shapes,
                rawBlankNote
        );
        System.out.println(email);
    }
}
