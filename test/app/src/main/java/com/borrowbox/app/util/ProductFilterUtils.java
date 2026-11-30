package com.borrowbox.app.util;

import com.borrowbox.app.model.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Utility functions for sorting and filtering campus product listings
 * by price and availability.
 */
public final class ProductFilterUtils {

    private ProductFilterUtils() {
    }

    /**
     * Sorts a list of products by daily rental price.
     */
    public static List<Product> sortByPrice(List<Product> products, boolean ascending) {
        if (products == null) {
            return new ArrayList<>();
        }
        List<Product> sortedList = new ArrayList<>(products);
        Collections.sort(sortedList, new Comparator<Product>() {
            @Override
            public int compare(Product p1, Product p2) {
                double price1 = p1 != null ? p1.getDailyRentalPrice() : 0.0;
                double price2 = p2 != null ? p2.getDailyRentalPrice() : 0.0;
                return ascending ? Double.compare(price1, price2) : Double.compare(price2, price1);
            }
        });
        return sortedList;
    }

    /**
     * Returns only available products from the input list.
     */
    public static List<Product> filterAvailableOnly(List<Product> products) {
        List<Product> availableList = new ArrayList<>();
        if (products == null) {
            return availableList;
        }
        for (Product p : products) {
            if (p != null && p.isAvailable()) {
                availableList.add(p);
            }
        }
        return availableList;
    }
}
