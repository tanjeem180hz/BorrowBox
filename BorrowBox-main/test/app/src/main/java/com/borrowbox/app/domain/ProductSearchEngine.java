package com.borrowbox.app.domain;

import com.borrowbox.app.model.Product;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Filter and search engine for campus product listings based on keywords,
 * categories, price bounds, and availability.
 */
public class ProductSearchEngine {

    public static final String CATEGORY_ALL = "All";

    private static final List<String> CATEGORIES = Arrays.asList(
            CATEGORY_ALL,
            "Study",
            "Electronics",
            "Camera",
            "Lab Gear",
            "Accessories",
            "Emergency"
    );

    /**
     * Returns standard campus product categories.
     */
    public static List<String> getCategories() {
        return new ArrayList<>(CATEGORIES);
    }

    /**
     * Filters a list of products by keyword query, category, price range, and availability.
     */
    public static List<Product> filterProducts(List<Product> products, String query,
                                              String category, double maxPrice,
                                              boolean onlyAvailable) {
        List<Product> results = new ArrayList<>();
        if (products == null) {
            return results;
        }

        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        String cat = category != null ? category.trim() : CATEGORY_ALL;

        for (Product p : products) {
            if (p == null) continue;

            // 1. Availability filter
            if (onlyAvailable && !p.isAvailable()) {
                continue;
            }

            // 2. Category filter
            if (!CATEGORY_ALL.equalsIgnoreCase(cat) && !cat.equalsIgnoreCase(p.getCategory())) {
                continue;
            }

            // 3. Price filter
            if (maxPrice > 0 && p.getDailyRentalPrice() > maxPrice) {
                continue;
            }

            // 4. Keyword search filter
            if (!q.isEmpty()) {
                String title = p.getProductName() != null ? p.getProductName().toLowerCase(Locale.ROOT) : "";
                String categoryText = p.getCategory() != null ? p.getCategory().toLowerCase(Locale.ROOT) : "";
                String desc = p.getCondition() != null ? p.getCondition().toLowerCase(Locale.ROOT) : "";

                boolean matchesTitle = title.contains(q);
                boolean matchesCategory = categoryText.contains(q);
                boolean matchesDesc = desc.contains(q);

                if (!matchesTitle && !matchesCategory && !matchesDesc) {
                    continue;
                }
            }

            results.add(p);
        }

        return results;
    }
}
