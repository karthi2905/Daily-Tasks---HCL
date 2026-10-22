package com.technova.productfilter.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable domain model representing a commercial product.
 * Enforces strict boundary validation and uses BigDecimal for financial precision.
 */
public final class Product {

    private final int productId;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final boolean inStock;

    public Product(int productId, String name, String category, BigDecimal price, boolean inStock) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Product ID must be strictly positive (> 0), received: " + productId);
        }
        Objects.requireNonNull(name, "Product name cannot be null");
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be blank or whitespace-only");
        }
        Objects.requireNonNull(category, "Product category cannot be null");
        if (category.trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be blank or whitespace-only");
        }
        Objects.requireNonNull(price, "Product price cannot be null");
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Product price cannot be negative, received: " + price);
        }

        this.productId = productId;
        this.name = name.trim();
        this.category = category.trim();
        this.price = price;
        this.inStock = inStock;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isInStock() {
        return inStock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return productId == product.productId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(productId);
    }

    @Override
    public String toString() {
        return String.format("Product[id=%d, name='%s', category='%s', price=$%.2f, inStock=%s]",
                productId, name, category, price, inStock ? "YES" : "NO");
    }
}
