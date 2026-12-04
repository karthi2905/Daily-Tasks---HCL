package com.technova.shapeinvoice.service;

import com.technova.shapeinvoice.model.Shape;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Renders customer invoice emails using a Java Text Block template.
 */
public class InvoiceEmailFormatter {

    private static final double RATE_PER_SQ_UNIT = 12.50;

    private final ShapeAreaCalculator areaCalculator;
    private final InputSanitizer sanitizer;

    public InvoiceEmailFormatter(ShapeAreaCalculator areaCalculator, InputSanitizer sanitizer) {
        this.areaCalculator = Objects.requireNonNull(areaCalculator, "Area calculator must not be null");
        this.sanitizer = Objects.requireNonNull(sanitizer, "Input sanitizer must not be null");
    }

    public String formatInvoiceEmail(
            String invoiceNumber,
            String rawCustomerName,
            String rawCustomerEmail,
            List<Shape> shapes,
            String rawDeliveryNote
    ) {
        String cleanInvoiceNo = sanitizer.cleanRequiredText(invoiceNumber, "Invoice number");
        String cleanName = sanitizer.cleanRequiredText(rawCustomerName, "Customer name");
        String cleanEmail = sanitizer.cleanRequiredText(rawCustomerEmail, "Customer email");
        String cleanNote = sanitizer.cleanOptionalText(rawDeliveryNote, "Standard dispatch");

        String lineItemsBlock = shapes.stream()
                .map(shape -> {
                    double area = areaCalculator.computeArea(shape);
                    double cost = area * RATE_PER_SQ_UNIT;
                    return "  - %-28s | Area: %8.2f sq.u | Amount: $%8.2f"
                            .formatted(areaCalculator.describe(shape), area, cost);
                })
                .collect(Collectors.joining("\n"));

        double totalArea = areaCalculator.computeTotalArea(shapes);
        double totalCost = totalArea * RATE_PER_SQ_UNIT;

        return """
                Subject: TechNova Fabrication Invoice [%s]
                To: %s <%s>

                Dear %s,

                Thank you for your custom fabrication order. Below is your itemized invoice:

                -----------------------------------------------------------------------
                %s
                -----------------------------------------------------------------------
                Total Surface Area : %.2f sq.u
                Rate per Sq. Unit  : $%.2f
                Total Amount Due   : $%.2f
                Delivery Note      : %s

                Regards,
                TechNova Billing Team
                """.formatted(
                cleanInvoiceNo,
                cleanName,
                cleanEmail,
                cleanName,
                lineItemsBlock,
                totalArea,
                RATE_PER_SQ_UNIT,
                totalCost,
                cleanNote
        );
    }
}
