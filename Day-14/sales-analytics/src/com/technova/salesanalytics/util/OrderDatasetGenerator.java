package com.technova.salesanalytics.util;

import com.technova.salesanalytics.model.Order;
import com.technova.salesanalytics.model.OrderStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Deterministic generator producing 1,000 realistic enterprise sales orders.
 */
public final class OrderDatasetGenerator implements Supplier<List<Order>> {

    public static final int DEFAULT_ORDER_COUNT = 1_000;
    private static final long DEFAULT_SEED = 42L;

    public static final OrderDatasetGenerator INSTANCE = new OrderDatasetGenerator(DEFAULT_ORDER_COUNT, DEFAULT_SEED);

    private record ProductCatalogItem(String name, String category, double unitPrice) {}
    private record CustomerProfile(String id, String name, int weight) {}

    private static final List<ProductCatalogItem> CATALOG = List.of(
            new ProductCatalogItem("4K UltraSharp Monitor", "Electronics", 549.00),
            new ProductCatalogItem("Noise-Cancelling Headset", "Electronics", 299.00),
            new ProductCatalogItem("USB-C Docking Station", "Electronics", 219.50),
            new ProductCatalogItem("Ergonomic Mesh Chair", "Furniture", 489.00),
            new ProductCatalogItem("Standing Desk Pro", "Furniture", 699.00),
            new ProductCatalogItem("Acoustic Meeting Pod", "Furniture", 1850.00),
            new ProductCatalogItem("Mechanical Keyboard", "Peripherals", 149.00),
            new ProductCatalogItem("Precision Wireless Mouse", "Peripherals", 89.50),
            new ProductCatalogItem("4K Conference Webcam", "Peripherals", 179.00),
            new ProductCatalogItem("Wi-Fi 7 Access Point", "Networking", 340.00),
            new ProductCatalogItem("24-Port Managed Switch", "Networking", 620.00),
            new ProductCatalogItem("Cat6A Patch Bundle", "Networking", 64.00),
            new ProductCatalogItem("Whiteboard Marker Pack", "Office Supplies", 18.50),
            new ProductCatalogItem("Recycled A4 Paper Box", "Office Supplies", 42.00),
            new ProductCatalogItem("Smart Badge Lanyard Kit", "Office Supplies", 27.50)
    );

    private static final List<CustomerProfile> CUSTOMERS = List.of(
            new CustomerProfile("CUST-001", "Apex Global Solutions", 6),
            new CustomerProfile("CUST-002", "Vanguard Robotics", 5),
            new CustomerProfile("CUST-003", "Nimbus Cloud Corp", 5),
            new CustomerProfile("CUST-004", "Meridian BioLabs", 3),
            new CustomerProfile("CUST-005", "Solstice FinTech", 3),
            new CustomerProfile("CUST-006", "Orion Logistics", 3),
            new CustomerProfile("CUST-007", "Vertex Systems", 2),
            new CustomerProfile("CUST-008", "Cobalt Analytics", 2),
            new CustomerProfile("CUST-009", "Helios Energy", 2),
            new CustomerProfile("CUST-010", "Atlas Manufacturing", 2),
            new CustomerProfile("CUST-011", "Prism Design Studio", 1),
            new CustomerProfile("CUST-012", "Crestline Media", 1),
            new CustomerProfile("CUST-013", "Aether Security", 1),
            new CustomerProfile("CUST-014", "Kinetix Mobility", 1),
            new CustomerProfile("CUST-015", "Polaris Retail", 1),
            new CustomerProfile("CUST-016", "Summit Healthcare", 1),
            new CustomerProfile("CUST-017", "Harbor Telecom", 1),
            new CustomerProfile("CUST-018", "Zenith Ventures", 1),
            new CustomerProfile("CUST-019", "Stratos Aerospace", 1),
            new CustomerProfile("CUST-020", "Redwood Education", 1)
    );

    private final int orderCount;
    private final long seed;

    public OrderDatasetGenerator(int orderCount, long seed) {
        if (orderCount <= 0) {
            throw new IllegalArgumentException("Order count must be positive");
        }
        this.orderCount = orderCount;
        this.seed = seed;
    }

    @Override
    public List<Order> get() {
        Random random = new Random(seed);
        LocalDate baseDate = LocalDate.of(2026, 1, 1);

        // Expand customer pool according to weights for realistic Pareto distribution
        List<CustomerProfile> weightedCustomers = CUSTOMERS.stream()
                .flatMap(c -> IntStream.range(0, c.weight()).mapToObj(i -> c))
                .toList();

        return IntStream.rangeClosed(1, orderCount)
                .mapToObj(i -> {
                    ProductCatalogItem item = CATALOG.get(random.nextInt(CATALOG.size()));
                    CustomerProfile customer = weightedCustomers.get(random.nextInt(weightedCustomers.size()));
                    int quantity = 1 + random.nextInt(6);

                    int statusRoll = random.nextInt(100);
                    OrderStatus status = statusRoll < 74
                            ? OrderStatus.COMPLETED
                            : (statusRoll < 89 ? OrderStatus.PENDING : OrderStatus.CANCELLED);

                    LocalDate orderDate = baseDate.plusDays(random.nextInt(330));

                    return new Order(
                            10_000L + i,
                            customer.id(),
                            customer.name(),
                            item.name(),
                            item.category(),
                            quantity,
                            item.unitPrice(),
                            status,
                            orderDate
                    );
                })
                .toList();
    }
}
