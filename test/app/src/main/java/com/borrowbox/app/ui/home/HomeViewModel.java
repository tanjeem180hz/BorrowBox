package com.borrowbox.app.ui.home;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.borrowbox.app.data.local.SessionManager;
import com.borrowbox.app.data.repository.ProductRepository;
import com.borrowbox.app.data.repository.RepositoryProvider;
import com.borrowbox.app.data.repository.UserRepository;
import com.borrowbox.app.model.Product;
import com.borrowbox.app.model.Student;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HomeViewModel extends AndroidViewModel {

    public enum SortMode {
        NEWEST,
        PRICE_ASC,
        PRICE_DESC,
        NEAREST
    }

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("All");
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> availableOnly = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> wishlistOnly = new MutableLiveData<>(false);
    private final MutableLiveData<String> conditionFilter = new MutableLiveData<>("All");
    private final MutableLiveData<Double> minPriceFilter = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> maxPriceFilter = new MutableLiveData<>(Double.MAX_VALUE);
    private final MutableLiveData<SortMode> sortMode = new MutableLiveData<>(SortMode.NEWEST);
    private final MediatorLiveData<List<Product>> filteredProducts = new MediatorLiveData<>();
    private final MutableLiveData<Long> currentUserIdLive = new MutableLiveData<>();
    private final LiveData<Student> currentUserLive;
    private final LiveData<List<Long>> wishlistIdsLive;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        RepositoryProvider provider = RepositoryProvider.getInstance(application);
        this.productRepository = provider.getProductRepository();
        this.userRepository = provider.getUserRepository();
        this.sessionManager = new SessionManager(application);

        this.currentUserIdLive.setValue(sessionManager.getLoggedInUserId());
        this.currentUserLive = Transformations.switchMap(currentUserIdLive, id ->
                userRepository.getStudentLive(id != null ? id : 1L));
        this.wishlistIdsLive = Transformations.switchMap(currentUserIdLive, id ->
                provider.getDatabase().wishlistDao().getBookmarkedProductIdsLive(id != null ? id : 1L));

        LiveData<List<Product>> allProducts = productRepository.getAllProductsLive();

        Runnable trigger = () -> applyFilter(
                allProducts.getValue(),
                selectedCategory.getValue(),
                searchQuery.getValue(),
                Boolean.TRUE.equals(availableOnly.getValue()),
                Boolean.TRUE.equals(wishlistOnly.getValue()),
                conditionFilter.getValue(),
                sortMode.getValue(),
                wishlistIdsLive.getValue()
        );

        filteredProducts.addSource(allProducts, p -> trigger.run());
        filteredProducts.addSource(selectedCategory, c -> trigger.run());
        filteredProducts.addSource(searchQuery, q -> trigger.run());
        filteredProducts.addSource(availableOnly, a -> trigger.run());
        filteredProducts.addSource(wishlistOnly, w -> trigger.run());
        filteredProducts.addSource(conditionFilter, cf -> trigger.run());
        filteredProducts.addSource(minPriceFilter, mp -> trigger.run());
        filteredProducts.addSource(maxPriceFilter, mp -> trigger.run());
        filteredProducts.addSource(sortMode, sm -> trigger.run());
        filteredProducts.addSource(wishlistIdsLive, ids -> trigger.run());
    }

    public LiveData<List<Product>> getFilteredProducts() {
        return filteredProducts;
    }

    public LiveData<Student> getCurrentUserLive() {
        return currentUserLive;
    }

    public void refreshUser() {
        currentUserIdLive.setValue(sessionManager.getLoggedInUserId());
    }

    public void setCategory(String category) {
        selectedCategory.setValue(category);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void setAvailableOnly(boolean only) {
        availableOnly.setValue(only);
    }

    public void setWishlistOnly(boolean only) {
        wishlistOnly.setValue(only);
    }

    public void setConditionFilter(String condition) {
        conditionFilter.setValue(condition);
    }

    public void setPriceRange(double min, double max) {
        minPriceFilter.setValue(min);
        maxPriceFilter.setValue(max);
    }

    public void setSortMode(SortMode mode) {
        sortMode.setValue(mode);
    }

    public SortMode getCurrentSortMode() {
        return sortMode.getValue() != null ? sortMode.getValue() : SortMode.NEWEST;
    }

    public boolean isAvailableOnly() {
        return Boolean.TRUE.equals(availableOnly.getValue());
    }

    public boolean isWishlistOnly() {
        return Boolean.TRUE.equals(wishlistOnly.getValue());
    }

    private void applyFilter(List<Product> list, String category, String query,
                             boolean onlyAvailable, boolean onlyWishlist,
                             String condFilter, SortMode sort, List<Long> wishlistIds) {
        if (list == null) {
            filteredProducts.setValue(new ArrayList<>());
            return;
        }

        Set<Long> bookmarked = wishlistIds != null ? new HashSet<>(wishlistIds) : Collections.emptySet();
        List<Product> result = new ArrayList<>();
        String normalizedQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        boolean isAllCategory = category == null || "All".equalsIgnoreCase(category);
        boolean isAllCondition = condFilter == null || "All".equalsIgnoreCase(condFilter) || "Any".equalsIgnoreCase(condFilter);
        double minP = minPriceFilter.getValue() != null ? minPriceFilter.getValue() : 0.0;
        double maxP = maxPriceFilter.getValue() != null ? maxPriceFilter.getValue() : Double.MAX_VALUE;

        for (Product product : list) {
            boolean matchesCategory = isAllCategory || product.getCategory().equalsIgnoreCase(category);
            boolean matchesAvail = !onlyAvailable || product.isAvailable();
            boolean matchesWishlist = !onlyWishlist || bookmarked.contains(product.getId());
            boolean matchesCondition = isAllCondition || product.getCondition().equalsIgnoreCase(condFilter);
            boolean matchesPrice = product.getPrice() >= minP && product.getPrice() <= maxP;
            boolean matchesQuery = normalizedQuery.isEmpty()
                    || product.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || product.getDescription().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || product.getBrand().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || product.getModel().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || product.getTags().toLowerCase(Locale.ROOT).contains(normalizedQuery);

            if (matchesCategory && matchesAvail && matchesWishlist && matchesCondition && matchesPrice && matchesQuery) {
                result.add(product);
            }
        }

        if (sort == SortMode.PRICE_ASC) {
            result.sort(Comparator.comparingInt(Product::getPrice));
        } else if (sort == SortMode.PRICE_DESC) {
            result.sort((a, b) -> Integer.compare(b.getPrice(), a.getPrice()));
        } else if (sort == SortMode.NEAREST) {
            double uLat = sessionManager.getUserLatitude();
            double uLon = sessionManager.getUserLongitude();
            result.sort((a, b) -> {
                double da = Math.hypot(a.getLatitude() - uLat, a.getLongitude() - uLon);
                double db = Math.hypot(b.getLatitude() - uLat, b.getLongitude() - uLon);
                return Double.compare(da, db);
            });
        }

        filteredProducts.setValue(result);
    }
}
