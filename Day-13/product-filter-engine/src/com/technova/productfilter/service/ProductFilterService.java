package com.technova.productfilter.service;

import com.technova.productfilter.model.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Service orchestrating functional operations on Product streams:
 * - Reusable and composed Predicates (and, or, negate)
 * - Chained Function transformations (andThen, compose)
 * - Decoupled Consumer printing
 * - Idiomatic Method References
 */
public class ProductFilterService {

    // =========================================================================
    // 1. Reusable Predicate Factories
    // =========================================================================

    /**
     * Predicate matching products with price >= minPrice.
     */
    public static Predicate<Product> minPrice(BigDecimal minPrice) {
        Objects.requireNonNull(minPrice, "Minimum price cannot be null");
        return product -> product.getPrice().compareTo(minPrice) >= 0;
    }

    /**
     * Predicate matching products with price <= maxPrice.
     */
    public static Predicate<Product> maxPrice(BigDecimal maxPrice) {
        Objects.requireNonNull(maxPrice, "Maximum price cannot be null");
        return product -> product.getPrice().compareTo(maxPrice) <= 0;
    }

    /**
     * Composed predicate matching products within [minPrice, maxPrice].
     * Validates that minPrice <= maxPrice before composing.
     */
    public static Predicate<Product> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        Objects.requireNonNull(minPrice, "Minimum price cannot be null");
        Objects.requireNonNull(maxPrice, "Maximum price cannot be null");
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(String.format(
                    "Invalid price range: minPrice (%s) cannot exceed maxPrice (%s)", minPrice, maxPrice));
        }
        return minPrice(minPrice).and(maxPrice(maxPrice));
    }

    /**
     * Predicate matching products by category (case-insensitive).
     */
    public static Predicate<Product> category(String category) {
        Objects.requireNonNull(category, "Category cannot be null");
        String trimmed = category.trim();
        return product -> product.getCategory().equalsIgnoreCase(trimmed);
    }

    /**
     * Predicate matching products currently in stock.
     * Expressed via method reference Product::isInStock.
     */
    public static Predicate<Product> inStock() {
        return Product::isInStock;
    }

    // =========================================================================
    // 2. Filter Execution Engine
    // =========================================================================

    /**
     * Filters a product collection using the provided predicate.
     * Returns an immutable copy of the results.
     */
    public List<Product> filter(List<Product> products, Predicate<Product> predicate) {
        Objects.requireNonNull(products, "Products list cannot be null");
        Objects.requireNonNull(predicate, "Filter predicate cannot be null");

        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (predicate.test(product)) {
                result.add(product);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // =========================================================================
    // 3. Function Chains for Transformations
    // =========================================================================

    /**
     * Function converting a Product into a normalized, trimmed uppercase name.
     */
    public static final Function<Product, String> EXTRACT_NORMALIZED_NAME =
            product -> product.getName().trim().toUpperCase();

    /**
     * Function decorating a name with a brand display tag.
     */
    public static final Function<String, String> FORMAT_DISPLAY_BADGE =
            name -> "[TECHNOVA VERIFIED] " + name;

    /**
     * Function appending a catalog SKU suffix based on string hash.
     */
    public static final Function<String, String> APPEND_CATALOG_ID =
            label -> label + " (SKU-" + Math.abs(label.hashCode() % 1000) + ")";

    /**
     * Composed pipeline: Product -> Normalized Name -> Display Badge -> Catalog ID.
     * Demonstrates Function.andThen() chaining.
     */
    public static final Function<Product, String> PRODUCT_DISPLAY_PIPELINE =
            EXTRACT_NORMALIZED_NAME
                    .andThen(FORMAT_DISPLAY_BADGE)
                    .andThen(APPEND_CATALOG_ID);

    /**
     * Transforms a list of products using a Function pipeline.
     */
    public <R> List<R> transform(List<Product> products, Function<Product, R> transformer) {
        Objects.requireNonNull(products, "Products list cannot be null");
        Objects.requireNonNull(transformer, "Transformer function cannot be null");

        return products.stream()
                .map(transformer)
                .collect(Collectors.toUnmodifiableList());
    }

    // =========================================================================
    // 4. Consumers for Display & Output
    // =========================================================================

    /**
     * Standard table-formatted console consumer.
     */
    public static final Consumer<Product> CONSOLE_CARD_PRINTER = product ->
            System.out.printf("  | #%-3d | %-30s | %-12s | $%8.2f | %-8s |%n",
                    product.getProductId(),
                    product.getName(),
                    product.getCategory(),
                    product.getPrice(),
                    product.isInStock() ? "IN STOCK" : "OUT OF STOCK");

    /**
     * Compact label consumer utilizing method references.
     */
    public static final Consumer<Product> COMPACT_PRINTER = System.out::println;

    /**
     * Iterates over a product collection and executes the supplied Consumer.
     * Decouples output formatting from business filtering logic.
     */
    public void printProducts(List<Product> products, Consumer<Product> consumer) {
        Objects.requireNonNull(products, "Products list cannot be null");
        Objects.requireNonNull(consumer, "Consumer cannot be null");

        products.forEach(consumer);
    }
}
