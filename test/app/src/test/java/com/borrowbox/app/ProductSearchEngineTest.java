package com.borrowbox.app;

import com.borrowbox.app.domain.ProductSearchEngine;
import com.borrowbox.app.model.Product;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for ProductSearchEngine filtering and keyword search.
 */
public class ProductSearchEngineTest {

    @Test
    public void testGetCategoriesNotNullAndContainsDefaults() {
        List<String> categories = ProductSearchEngine.getCategories();
        assertNotNull(categories);
        assertTrue(categories.contains("All"));
        assertTrue(categories.contains("Study"));
        assertTrue(categories.contains("Electronics"));
    }

    @Test
    public void testFilterByQueryAndCategory() {
        List<Product> products = new ArrayList<>();

        Product p1 = new Product("P1", 1L, "Casio Calculator", "Study", "Good condition", 50.0, 300.0, "Good", true, Collections.emptyList());
        Product p2 = new Product("P2", 2L, "Logitech Mouse", "Electronics", "Wireless mouse", 30.0, 150.0, "Excellent", true, Collections.emptyList());
        Product p3 = new Product("P3", 3L, "HDMI Cable", "Electronics", "2 meter cable", 20.0, 100.0, "Good", false, Collections.emptyList());

        products.add(p1);
        products.add(p2);
        products.add(p3);

        // Filter by category "Study"
        List<Product> studyProducts = ProductSearchEngine.filterProducts(products, "", "Study", 0, false);
        assertEquals(1, studyProducts.size());
        assertEquals("Casio Calculator", studyProducts.get(0).getProductName());

        // Filter by query "mouse"
        List<Product> mouseProducts = ProductSearchEngine.filterProducts(products, "mouse", "All", 0, false);
        assertEquals(1, mouseProducts.size());
        assertEquals("Logitech Mouse", mouseProducts.get(0).getProductName());

        // Filter by availability (onlyAvailable = true)
        List<Product> availableProducts = ProductSearchEngine.filterProducts(products, "", "All", 0, true);
        assertEquals(2, availableProducts.size());

        // Filter by max price 40.0
        List<Product> cheapProducts = ProductSearchEngine.filterProducts(products, "", "All", 40.0, false);
        assertEquals(2, cheapProducts.size());
    }
}
