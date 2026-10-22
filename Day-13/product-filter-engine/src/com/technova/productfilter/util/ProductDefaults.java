package com.technova.productfilter.util;

import com.technova.productfilter.model.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Utility supplying sample datasets for the Product Filter Engine.
 * Implements Supplier<List<Product>> demonstrating on-demand generation without caching.
 */
public final class ProductDefaults implements Supplier<List<Product>> {

    /**
     * Singleton instance or factory supplier.
     */
    public static final Supplier<List<Product>> INSTANCE = new ProductDefaults();

    private ProductDefaults() {
        // Prevent manual instantiation outside supplier idiom
    }

    /**
     * Supplies a fresh dataset of 10 fictional products across multiple categories.
     * Note: A Supplier evaluates on-demand; each invocation constructs and returns a new list.
     *
     * @return fresh unmodifiable List of default products
     */
    @Override
    public List<Product> get() {
        List<Product> products = new ArrayList<>(10);

        products.add(new Product(1, "UltraVision 4K Monitor", "Electronics", new BigDecimal("399.99"), true));
        products.add(new Product(2, "ErgoComfort Mesh Chair", "Furniture", new BigDecimal("249.50"), true));
        products.add(new Product(3, "NoiseCancel Pro Headphones", "Audio", new BigDecimal("179.00"), false)); // Out of stock
        products.add(new Product(4, "ThunderBolt 4 Docking Station", "Electronics", new BigDecimal("199.99"), true));
        products.add(new Product(5, "Solid Oak Executive Desk", "Furniture", new BigDecimal("850.00"), false)); // Out of stock
        products.add(new Product(6, "Mechanical Keyboard RGB", "Electronics", new BigDecimal("129.99"), true));
        products.add(new Product(7, "Studio Monitor Speakers", "Audio", new BigDecimal("349.00"), true));
        products.add(new Product(8, "Ergonomic Vertical Mouse", "Electronics", new BigDecimal("49.99"), true));
        products.add(new Product(9, "Wireless Lavalier Mic", "Audio", new BigDecimal("89.95"), true));
        products.add(new Product(10, "Steel Filing Cabinet", "Office", new BigDecimal("149.00"), false)); // Out of stock

        return Collections.unmodifiableList(products);
    }
}
