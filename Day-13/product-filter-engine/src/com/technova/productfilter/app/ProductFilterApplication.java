package com.technova.productfilter.app;

import com.technova.productfilter.model.Product;
import com.technova.productfilter.service.ProductFilterService;
import com.technova.productfilter.util.ProductDefaults;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Main application demonstrating all 9 functional requirements of Day 13:
 * 1. Default products supplied by Supplier
 * 2. All products display
 * 3. Price filtering
 * 4. Category filtering
 * 5. In-stock filtering
 * 6. Composed Predicate filtering (and, or, negate)
 * 7. Function-chain transformations (andThen)
 * 8. Consumer-based printing
 * 9. Method-reference examples
 */
public class ProductFilterApplication {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   Day 13 — Product Filter Engine: Functional Interfaces & Method References    ");
        System.out.println("================================================================================");

        ProductFilterService service = new ProductFilterService();

        // ---------------------------------------------------------------------
        // 1. Default Products Supplied by Supplier
        // ---------------------------------------------------------------------
        System.out.println("\n--- 1. Default Products Supplied by Supplier ---");
        Supplier<List<Product>> supplier = ProductDefaults.INSTANCE;
        List<Product> products = supplier.get();
        System.out.printf("Supplier generated %d default products on demand.%n", products.size());

        // ---------------------------------------------------------------------
        // 2. All Products Display via Consumer
        // ---------------------------------------------------------------------
        System.out.println("\n--- 2. All Products in Catalog (Consumer-based tabular printing) ---");
        printHeader();
        service.printProducts(products, ProductFilterService.CONSOLE_CARD_PRINTER);
        printFooter();

        // ---------------------------------------------------------------------
        // 3. Price Filtering (Min Price and Price Range)
        // ---------------------------------------------------------------------
        System.out.println("\n--- 3. Price Filtering: Products between $100.00 and $300.00 ---");
        Predicate<Product> priceRangeFilter = ProductFilterService.priceBetween(
                new BigDecimal("100.00"), new BigDecimal("300.00"));
        List<Product> priceFiltered = service.filter(products, priceRangeFilter);
        printHeader();
        service.printProducts(priceFiltered, ProductFilterService.CONSOLE_CARD_PRINTER);
        printFooter();

        // ---------------------------------------------------------------------
        // 4. Category Filtering (Case-Insensitive)
        // ---------------------------------------------------------------------
        System.out.println("\n--- 4. Category Filtering: Category = 'electronics' (case-insensitive) ---");
        Predicate<Product> electronicsFilter = ProductFilterService.category("electronics");
        List<Product> electronics = service.filter(products, electronicsFilter);
        printHeader();
        service.printProducts(electronics, ProductFilterService.CONSOLE_CARD_PRINTER);
        printFooter();

        // ---------------------------------------------------------------------
        // 5. In-Stock Filtering
        // ---------------------------------------------------------------------
        System.out.println("\n--- 5. In-Stock Filtering (Method Reference Product::isInStock) ---");
        Predicate<Product> inStockFilter = ProductFilterService.inStock();
        List<Product> inStockProducts = service.filter(products, inStockFilter);
        printHeader();
        service.printProducts(inStockProducts, ProductFilterService.CONSOLE_CARD_PRINTER);
        printFooter();

        // ---------------------------------------------------------------------
        // 6. Composed Predicate Filtering (and, or, negate)
        // ---------------------------------------------------------------------
        System.out.println("\n--- 6. Composed Predicate Filtering ---");

        // Combination A: Electronics AND In-Stock AND Price <= $200
        System.out.println("6A. Composed AND: Electronics + In Stock + Price <= $200.00");
        Predicate<Product> affordableInStockElectronics = electronicsFilter
                .and(inStockFilter)
                .and(ProductFilterService.maxPrice(new BigDecimal("200.00")));

        List<Product> comboA = service.filter(products, affordableInStockElectronics);
        printHeader();
        service.printProducts(comboA, ProductFilterService.CONSOLE_CARD_PRINTER);
        printFooter();

        // Combination B: Furniture OR Audio
        System.out.println("\n6B. Composed OR: Category == 'Furniture' OR Category == 'Audio'");
        Predicate<Product> furnitureOrAudio = ProductFilterService.category("Furniture")
                .or(ProductFilterService.category("Audio"));

        List<Product> comboB = service.filter(products, furnitureOrAudio);
        printHeader();
        service.printProducts(comboB, ProductFilterService.CONSOLE_CARD_PRINTER);
        printFooter();

        // Combination C: Negate (Out-of-Stock items)
        System.out.println("\n6C. Composed NEGATE: NOT In-Stock (!Product::isInStock)");
        Predicate<Product> outOfStockFilter = inStockFilter.negate();
        List<Product> comboC = service.filter(products, outOfStockFilter);
        printHeader();
        service.printProducts(comboC, ProductFilterService.CONSOLE_CARD_PRINTER);
        printFooter();

        // ---------------------------------------------------------------------
        // 7. Function-Chain Transformations
        // ---------------------------------------------------------------------
        System.out.println("\n--- 7. Function-Chain Transformations (Product -> Name -> Badge -> SKU) ---");
        List<String> transformedLabels = service.transform(products, ProductFilterService.PRODUCT_DISPLAY_PIPELINE);
        transformedLabels.forEach(label -> System.out.println("  Transformed Label: " + label));

        // ---------------------------------------------------------------------
        // 8. Consumer-Based Printing
        // ---------------------------------------------------------------------
        System.out.println("\n--- 8. Consumer-Based Printing (Custom Lambda Consumer) ---");
        Consumer<Product> summaryConsumer = p ->
                System.out.printf("  [ITEM %d] %s -> $%.2f%n", p.getProductId(), p.getName(), p.getPrice());
        service.printProducts(comboA, summaryConsumer);

        // ---------------------------------------------------------------------
        // 9. Method-Reference Examples
        // ---------------------------------------------------------------------
        System.out.println("\n--- 9. Method-Reference Examples ---");
        System.out.println("Demonstrating 4 canonical method reference conversions:");

        // 1. Instance method of arbitrary object of particular type: product -> product.getName() -> Product::getName
        Function<Product, String> nameExtractor = Product::getName;
        System.out.println("  1. Product::getName -> First item: " + nameExtractor.apply(products.get(0)));

        // 2. Instance method of particular type: product -> product.isInStock() -> Product::isInStock
        Predicate<Product> stockRef = Product::isInStock;
        System.out.println("  2. Product::isInStock -> First item in stock? " + stockRef.test(products.get(0)));

        // 3. Instance method of an existing object: product -> System.out.println(product) -> System.out::println
        System.out.println("  3. System.out::println -> Outputting first product via reference:");
        Consumer<Product> sysOutRef = System.out::println;
        sysOutRef.accept(products.get(0));

        // 4. Object::toString
        Function<Product, String> toStringRef = Product::toString;
        System.out.println("  4. Product::toString -> Output: " + toStringRef.apply(products.get(1)));

        System.out.println("\n================================================================================");
        System.out.println("   Day 13 Verification Complete: All Functional Scenarios Executed!             ");
        System.out.println("================================================================================");
    }

    private static void printHeader() {
        System.out.println("  +------+--------------------------------+--------------+-----------+------------+");
        System.out.println("  | ID   | Product Name                   | Category     | Price     | Status     |");
        System.out.println("  +------+--------------------------------+--------------+-----------+------------+");
    }

    private static void printFooter() {
        System.out.println("  +------+--------------------------------+--------------+-----------+------------+");
    }
}
