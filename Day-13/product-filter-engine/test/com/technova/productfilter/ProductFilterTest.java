package com.technova.productfilter;

import com.technova.productfilter.model.Product;
import com.technova.productfilter.service.ProductFilterService;
import com.technova.productfilter.util.ProductDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 13 — Product Filter Engine Unit Tests")
class ProductFilterTest {

    private ProductFilterService service;
    private List<Product> defaultProducts;

    @BeforeEach
    void setUp() {
        service = new ProductFilterService();
        defaultProducts = ProductDefaults.INSTANCE.get();
    }

    @Test
    @DisplayName("Product Model: Correctly instantiates valid product and enforces immutability")
    void testValidProductCreation() {
        Product p = new Product(101, "Precision Mouse", "Electronics", new BigDecimal("59.90"), true);
        assertEquals(101, p.getProductId());
        assertEquals("Precision Mouse", p.getName());
        assertEquals("Electronics", p.getCategory());
        assertEquals(new BigDecimal("59.90"), p.getPrice());
        assertTrue(p.isInStock());
    }

    @Test
    @DisplayName("Product Model: Rejects non-positive IDs, blank names, blank categories, and negative prices")
    void testInvalidProductInputs() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(0, "Desk", "Furniture", BigDecimal.TEN, true));
        assertThrows(IllegalArgumentException.class, () ->
                new Product(-1, "Desk", "Furniture", BigDecimal.TEN, true));
        assertThrows(NullPointerException.class, () ->
                new Product(1, null, "Furniture", BigDecimal.TEN, true));
        assertThrows(IllegalArgumentException.class, () ->
                new Product(1, "   ", "Furniture", BigDecimal.TEN, true));
        assertThrows(NullPointerException.class, () ->
                new Product(1, "Desk", null, BigDecimal.TEN, true));
        assertThrows(IllegalArgumentException.class, () ->
                new Product(1, "Desk", "  ", BigDecimal.TEN, true));
        assertThrows(NullPointerException.class, () ->
                new Product(1, "Desk", "Furniture", null, true));
        assertThrows(IllegalArgumentException.class, () ->
                new Product(1, "Desk", "Furniture", new BigDecimal("-0.01"), true));
    }

    @Test
    @DisplayName("Supplier: Produces at least 8 default products across multiple categories")
    void testSupplierDataset() {
        assertNotNull(defaultProducts);
        assertTrue(defaultProducts.size() >= 8, "Must contain at least 8 default products");

        long categoryCount = defaultProducts.stream()
                .map(Product::getCategory)
                .distinct()
                .count();
        assertTrue(categoryCount >= 3, "Must span at least 3 distinct categories");

        boolean hasInStock = defaultProducts.stream().anyMatch(Product::isInStock);
        boolean hasOutOfStock = defaultProducts.stream().anyMatch(p -> !p.isInStock());
        assertTrue(hasInStock && hasOutOfStock, "Must contain both in-stock and out-of-stock items");
    }

    @Test
    @DisplayName("Predicates: Price boundary filtering (minPrice and maxPrice)")
    void testPriceBoundaryFiltering() {
        Predicate<Product> min200 = ProductFilterService.minPrice(new BigDecimal("200.00"));
        List<Product> expensive = service.filter(defaultProducts, min200);
        assertTrue(expensive.stream().allMatch(p -> p.getPrice().compareTo(new BigDecimal("200.00")) >= 0));

        Predicate<Product> max150 = ProductFilterService.maxPrice(new BigDecimal("150.00"));
        List<Product> budget = service.filter(defaultProducts, max150);
        assertTrue(budget.stream().allMatch(p -> p.getPrice().compareTo(new BigDecimal("150.00")) <= 0));
    }

    @Test
    @DisplayName("Predicates: Price range validation rejects min > max")
    void testPriceRangeValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                ProductFilterService.priceBetween(new BigDecimal("500.00"), new BigDecimal("100.00")));

        Predicate<Product> validRange = ProductFilterService.priceBetween(
                new BigDecimal("100.00"), new BigDecimal("200.00"));
        List<Product> matches = service.filter(defaultProducts, validRange);
        assertTrue(matches.stream().allMatch(p ->
                p.getPrice().compareTo(new BigDecimal("100.00")) >= 0 &&
                        p.getPrice().compareTo(new BigDecimal("200.00")) <= 0));
    }

    @Test
    @DisplayName("Predicates: Case-insensitive category filtering")
    void testCaseInsensitiveCategoryFiltering() {
        Predicate<Product> lower = ProductFilterService.category("electronics");
        Predicate<Product> upper = ProductFilterService.category("ELECTRONICS");
        Predicate<Product> mixed = ProductFilterService.category("ElEcTrOnIcS");

        List<Product> lowerMatches = service.filter(defaultProducts, lower);
        List<Product> upperMatches = service.filter(defaultProducts, upper);
        List<Product> mixedMatches = service.filter(defaultProducts, mixed);

        assertFalse(lowerMatches.isEmpty());
        assertEquals(lowerMatches.size(), upperMatches.size());
        assertEquals(lowerMatches.size(), mixedMatches.size());
    }

    @Test
    @DisplayName("Predicates: In-stock and out-of-stock filtering using negate()")
    void testInStockAndNegateFiltering() {
        Predicate<Product> inStock = ProductFilterService.inStock();
        Predicate<Product> outOfStock = inStock.negate();

        List<Product> available = service.filter(defaultProducts, inStock);
        List<Product> unavailable = service.filter(defaultProducts, outOfStock);

        assertEquals(defaultProducts.size(), available.size() + unavailable.size());
        assertTrue(available.stream().allMatch(Product::isInStock));
        assertTrue(unavailable.stream().noneMatch(Product::isInStock));
    }

    @Test
    @DisplayName("Predicates: Composed predicates (and, or)")
    void testComposedPredicates() {
        // AND: Electronics and In-Stock
        Predicate<Product> inStockElectronics = ProductFilterService.category("Electronics")
                .and(ProductFilterService.inStock());
        List<Product> resultAnd = service.filter(defaultProducts, inStockElectronics);
        assertTrue(resultAnd.stream().allMatch(p -> p.getCategory().equalsIgnoreCase("Electronics") && p.isInStock()));

        // OR: Furniture OR Audio
        Predicate<Product> furnitureOrAudio = ProductFilterService.category("Furniture")
                .or(ProductFilterService.category("Audio"));
        List<Product> resultOr = service.filter(defaultProducts, furnitureOrAudio);
        assertTrue(resultOr.stream().allMatch(p ->
                p.getCategory().equalsIgnoreCase("Furniture") || p.getCategory().equalsIgnoreCase("Audio")));
    }

    @Test
    @DisplayName("Filter Engine: Safely handles empty product collections and null checks")
    void testEmptyListAndNullGuards() {
        List<Product> emptyList = Collections.emptyList();
        List<Product> filteredEmpty = service.filter(emptyList, ProductFilterService.inStock());
        assertTrue(filteredEmpty.isEmpty());

        assertThrows(NullPointerException.class, () -> service.filter(null, ProductFilterService.inStock()));
        assertThrows(NullPointerException.class, () -> service.filter(defaultProducts, null));
    }

    @Test
    @DisplayName("Function Chaining: Transforms products through pipeline using andThen()")
    void testFunctionChainingPipeline() {
        List<String> labels = service.transform(defaultProducts, ProductFilterService.PRODUCT_DISPLAY_PIPELINE);
        assertEquals(defaultProducts.size(), labels.size());

        for (String label : labels) {
            assertTrue(label.startsWith("[TECHNOVA VERIFIED]"));
            assertTrue(label.contains("SKU-"));
        }
    }

    @Test
    @DisplayName("Consumer: Decoupled consumer iterates and processes products")
    void testConsumerExecution() {
        List<Integer> consumedIds = new ArrayList<>();
        Consumer<Product> idCollector = p -> consumedIds.add(p.getProductId());

        service.printProducts(defaultProducts, idCollector);
        assertEquals(defaultProducts.size(), consumedIds.size());
        assertEquals(1, consumedIds.get(0));
    }
}
