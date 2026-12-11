package com.technova.copilotlab.data;

import com.technova.copilotlab.model.CustomerTier;
import com.technova.copilotlab.model.OrderRecord;
import com.technova.copilotlab.model.OrderStatus;
import com.technova.copilotlab.model.VipAverageResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Deterministic test dataset with hand-computed ground truth answers for all
 * 3 Java Stream pipelines and all 3 SQL reports.
 */
public final class KnownTestDataset {

    private KnownTestDataset() {
    }

    public static List<OrderRecord> orders() {
        return List.of(
                new OrderRecord("ORD-01", "CUST-101", "Aarav Mehta", CustomerTier.VIP,
                        "Electronics", "Laptop Pro 15", 1, new BigDecimal("1000.00"),
                        new BigDecimal("10"), OrderStatus.COMPLETED, LocalDate.of(2026, 11, 1)),
                new OrderRecord("ORD-02", "CUST-101", "Aarav Mehta", CustomerTier.VIP,
                        "Peripherals", "Mechanical Keyboard", 2, new BigDecimal("100.00"),
                        BigDecimal.ZERO, OrderStatus.COMPLETED, LocalDate.of(2026, 11, 3)),
                new OrderRecord("ORD-03", "CUST-102", "Diya Nair", CustomerTier.REGULAR,
                        "Electronics", "4K Monitor", 1, new BigDecimal("400.00"),
                        new BigDecimal("10"), OrderStatus.COMPLETED, LocalDate.of(2026, 11, 4)),
                new OrderRecord("ORD-04", "CUST-102", "Diya Nair", CustomerTier.REGULAR,
                        "Peripherals", "USB-C Hub", 3, new BigDecimal("50.00"),
                        BigDecimal.ZERO, OrderStatus.CANCELLED, LocalDate.of(2026, 11, 5)),
                new OrderRecord("ORD-05", "CUST-103", "Rohan Verma", CustomerTier.VIP,
                        "Furniture", "Ergo Chair", 2, new BigDecimal("300.00"),
                        BigDecimal.ZERO, OrderStatus.COMPLETED, LocalDate.of(2026, 11, 6)),
                new OrderRecord("ORD-06", "CUST-103", "Rohan Verma", CustomerTier.VIP,
                        "Electronics", "Laptop Pro 15", 1, new BigDecimal("1000.00"),
                        new BigDecimal("20"), OrderStatus.REFUNDED, LocalDate.of(2026, 11, 7)),
                new OrderRecord("ORD-07", "CUST-101", "Aarav Mehta", CustomerTier.VIP,
                        "Furniture", "Ergo Chair", 1, new BigDecimal("300.00"),
                        BigDecimal.ZERO, OrderStatus.COMPLETED, LocalDate.of(2026, 11, 8)),
                new OrderRecord("ORD-08", "CUST-102", "Diya Nair", CustomerTier.REGULAR,
                        "Peripherals", "Mechanical Keyboard", 1, new BigDecimal("100.00"),
                        BigDecimal.ZERO, OrderStatus.PENDING, LocalDate.of(2026, 11, 9))
        );
    }

    /**
     * Expected SP-1: Completed net revenue by category sorted descending.
     * Electronics: 900.00 + 360.00 = 1260.00
     * Furniture:   600.00 + 300.00 =  900.00
     * Peripherals: 200.00          =  200.00
     */
    public static Map<String, BigDecimal> expectedRevenueByCategory() {
        Map<String, BigDecimal> expected = new LinkedHashMap<>();
        expected.put("Electronics", new BigDecimal("1260.00"));
        expected.put("Furniture", new BigDecimal("900.00"));
        expected.put("Peripherals", new BigDecimal("200.00"));
        return expected;
    }

    /**
     * Expected SP-2: Latest completed order ID per customer sorted ascending by customerId.
     */
    public static Map<String, String> expectedLatestCompletedOrderIdByCustomer() {
        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("CUST-101", "ORD-07");
        expected.put("CUST-102", "ORD-03");
        expected.put("CUST-103", "ORD-05");
        return expected;
    }

    /**
     * Expected SP-3: Top 2 VIP customers with >= 2 completed units, sorted by avg completed order value descending.
     * CUST-103: 600.00 / 1 = 600.00 (2 units)
     * CUST-101: (900.00 + 200.00 + 300.00) / 3 = 466.67 (4 units)
     */
    public static List<VipAverageResult> expectedTopVipAverages() {
        return List.of(
                new VipAverageResult("CUST-103", "Rohan Verma", 1, 2, new BigDecimal("600.00")),
                new VipAverageResult("CUST-101", "Aarav Mehta", 3, 4, new BigDecimal("466.67"))
        );
    }
}
