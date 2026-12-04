package com.technova.shapeinvoice;

import com.technova.shapeinvoice.model.Circle;
import com.technova.shapeinvoice.model.Rectangle;
import com.technova.shapeinvoice.model.Shape;
import com.technova.shapeinvoice.model.Triangle;
import com.technova.shapeinvoice.service.InputSanitizer;
import com.technova.shapeinvoice.service.InvoiceEmailFormatter;
import com.technova.shapeinvoice.service.ShapeAreaCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapeInvoiceTest {

    private ShapeAreaCalculator calculator;
    private InputSanitizer sanitizer;
    private InvoiceEmailFormatter formatter;

    @BeforeEach
    void setUp() {
        calculator = new ShapeAreaCalculator();
        sanitizer = new InputSanitizer();
        formatter = new InvoiceEmailFormatter(calculator, sanitizer);
    }

    @Test
    void computesAreaViaExhaustivePatternMatchingSwitch() {
        Shape circle = new Circle(5.0);
        Shape rectangle = new Rectangle(4.0, 6.0);
        Shape triangle = new Triangle(6.0, 4.0);

        assertEquals(Math.PI * 25.0, calculator.computeArea(circle), 0.0001);
        assertEquals(24.0, calculator.computeArea(rectangle), 0.0001);
        assertEquals(12.0, calculator.computeArea(triangle), 0.0001);
        assertEquals(Math.PI * 25.0 + 36.0, calculator.computeTotalArea(List.of(circle, rectangle, triangle)), 0.0001);
    }

    @Test
    void rejectsInvalidShapeDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Circle(0.0));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(-2.0, 5.0));
        assertThrows(IllegalArgumentException.class, () -> new Triangle(4.0, Double.NaN));
    }

    @Test
    void throwsUnsupportedOperationExceptionWhenMutatingListOf() {
        List<Shape> immutableShapes = List.of(new Circle(5.0), new Rectangle(4.0, 6.0));

        assertThrows(UnsupportedOperationException.class, () -> immutableShapes.add(new Triangle(3.0, 4.0)));
        assertThrows(UnsupportedOperationException.class, () -> immutableShapes.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> immutableShapes.set(0, new Circle(1.0)));
    }

    @Test
    void cleansUserInputUsingStripAndIsBlankIncludingUnicodeWhitespace() {
        assertEquals("Aarav Sharma", sanitizer.cleanRequiredText("\u2003  Aarav Sharma \t\n", "Name"));
        assertEquals("Default", sanitizer.cleanOptionalText(" \u2003 \n ", "Default"));
        assertEquals(List.of("Priority", "Fragile"),
                sanitizer.cleanNonBlankEntries(Arrays.asList("  Priority ", "   ", "\u2003Fragile\t", null, "")));

        assertThrows(IllegalArgumentException.class, () -> sanitizer.cleanRequiredText(" \u2003 \t ", "Name"));
        assertThrows(IllegalArgumentException.class, () -> sanitizer.cleanRequiredText(null, "Name"));
    }

    @Test
    void rendersTextBlockInvoiceEmailWithSanitizedFields() {
        List<Shape> shapes = List.of(new Rectangle(4.0, 5.0), new Triangle(6.0, 4.0));
        String email = formatter.formatInvoiceEmail(
                "  INV-017 ",
                "\u2003  Bhavya Nair  ",
                " bhavya@technova.io ",
                shapes,
                "   "
        );

        assertTrue(email.contains("Subject: TechNova Fabrication Invoice [INV-017]"));
        assertTrue(email.contains("To: Bhavya Nair <bhavya@technova.io>"));
        assertTrue(email.contains("Dear Bhavya Nair,"));
        assertTrue(email.contains("Rectangle (4.00 x 5.00)"));
        assertTrue(email.contains("Triangle (b=6.00, h=4.00)"));
        assertTrue(email.contains("Total Surface Area : 32.00 sq.u"));
        assertTrue(email.contains("Total Amount Due   : $400.00"));
        assertTrue(email.contains("Delivery Note      : Standard dispatch"));
    }
}
