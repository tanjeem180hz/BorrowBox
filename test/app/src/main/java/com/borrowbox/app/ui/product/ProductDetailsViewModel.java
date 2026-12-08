package com.borrowbox.app.ui.product;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.borrowbox.app.data.local.SessionManager;
import com.borrowbox.app.data.repository.ProductRepository;
import com.borrowbox.app.data.repository.RentalRepository;
import com.borrowbox.app.data.repository.RepositoryProvider;
import com.borrowbox.app.data.repository.UserRepository;
import com.borrowbox.app.domain.DailyPricing;
import com.borrowbox.app.domain.HourlyPricing;
import com.borrowbox.app.domain.PricingStrategy;
import com.borrowbox.app.model.PriceUnit;
import com.borrowbox.app.model.Product;
import com.borrowbox.app.model.Rental;
import com.borrowbox.app.model.RentalStatus;
import com.borrowbox.app.model.Student;
import java.util.UUID;

public class ProductDetailsViewModel extends AndroidViewModel {

    private final ProductRepository productRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<Integer> selectedDuration = new MutableLiveData<>(2);
    private final MutableLiveData<PriceUnit> selectedUnit = new MutableLiveData<>(PriceUnit.HOUR);
    private final MutableLiveData<Integer> calculatedCost = new MutableLiveData<>(20);
    private final MutableLiveData<Long> requestSuccess = new MutableLiveData<>(null);
    private final MutableLiveData<String> requestError = new MutableLiveData<>(null);

    private final PricingStrategy hourlyPricing = new HourlyPricing();
    private final PricingStrategy dailyPricing = new DailyPricing();

    public ProductDetailsViewModel(@NonNull Application application) {
        super(application);
        RepositoryProvider provider = RepositoryProvider.getInstance(application);
        this.productRepository = provider.getProductRepository();
        this.rentalRepository = provider.getRentalRepository();
        this.userRepository = provider.getUserRepository();
        this.sessionManager = new SessionManager(application);
    }

    public LiveData<Product> getProductLive(long productId) {
        return productRepository.getProductByIdLive(productId);
    }

    public LiveData<Student> getOwnerLive(long ownerId) {
        return userRepository.getStudentLive(ownerId);
    }

    public LiveData<Integer> getSelectedDuration() { return selectedDuration; }
    public LiveData<Integer> getCalculatedCost() { return calculatedCost; }
    public LiveData<Long> getRequestSuccess() { return requestSuccess; }
    public LiveData<String> getRequestError() { return requestError; }
    public long getLoggedInUserId() { return sessionManager.getLoggedInUserId(); }
    public boolean isGuest() { return sessionManager.isGuest(); }

    public LiveData<Integer> isBookmarkedLive(long productId) {
        return RepositoryProvider.getInstance(getApplication())
                .getDatabase().wishlistDao().isBookmarkedLive(getLoggedInUserId(), productId);
    }

    public void toggleWishlist(long productId) {
        if (isGuest()) {
            requestError.setValue("Sign in to bookmark items.");
            return;
        }
        long userId = getLoggedInUserId();
        com.borrowbox.app.util.AppExecutors.getInstance().diskIO().execute(() -> {
            com.borrowbox.app.data.local.WishlistDao dao = RepositoryProvider.getInstance(getApplication())
                    .getDatabase().wishlistDao();
            if (dao.isBookmarkedSync(userId, productId) > 0) {
                dao.remove(userId, productId);
            } else {
                dao.insert(new com.borrowbox.app.model.WishlistItem(userId, productId, System.currentTimeMillis()));
            }
        });
    }

    public void setDuration(int units, Product product) {
        setDuration(units, product != null ? product.getPriceUnit() : PriceUnit.HOUR, product);
    }

    public void setDuration(int units, PriceUnit unit, Product product) {
        selectedDuration.setValue(units);
        selectedUnit.setValue(unit);
        if (product != null) {
            int cost;
            if (unit == PriceUnit.DAY) {
                int dailyRate = product.getPriceUnit() == PriceUnit.DAY
                        ? product.getPrice()
                        : (product.getDailyRentalPrice() > 0 ? (int) product.getDailyRentalPrice() : product.getPrice() * 5);
                cost = dailyPricing.calculateTotalCost(dailyRate, units);
            } else {
                int hourlyRate = product.getPriceUnit() == PriceUnit.HOUR
                        ? product.getPrice()
                        : Math.max(10, (int) Math.round(product.getPrice() / 5.0));
                cost = hourlyPricing.calculateTotalCost(hourlyRate, units);
            }
            calculatedCost.setValue(cost);
        }
    }

    public void requestRental(Product product, boolean isUrgent) {
        if (product == null) return;
        if (sessionManager.isGuest()) {
            requestError.setValue("Please sign in as a student to request a rental.");
            return;
        }

        long borrowerId = sessionManager.getLoggedInUserId();
        int duration = selectedDuration.getValue() != null ? selectedDuration.getValue() : 1;
        PriceUnit unit = selectedUnit.getValue() != null ? selectedUnit.getValue() : product.getPriceUnit();
        int cost = calculatedCost.getValue() != null ? calculatedCost.getValue() : product.getPrice();
        int deposit = product.getSecurityDeposit() >= 0 ? (int) product.getSecurityDeposit() : 200;

        com.borrowbox.app.util.AppExecutors.getInstance().diskIO().execute(() -> {
            Student borrower = RepositoryProvider.getInstance(getApplication())
                    .getDatabase().studentDao().getStudentById(borrowerId);
            if (borrower != null && com.borrowbox.app.domain.TrustScoreEngine.isBorrowingRestricted(borrower.getTrustScore())) {
                if (com.borrowbox.app.domain.TrustScoreEngine.isDepositItemLocked(borrower.getTrustScore(), deposit)) {
                    requestError.postValue("Trust Score below 50: deposit-required items are locked and account is flagged for admin review.");
                } else {
                    requestError.postValue("Borrowing restricted: Trust Score is below 50/100 (account flagged for admin review).");
                }
                return;
            }

            Rental rental = new Rental();
            rental.setProductId(product.getId());
            rental.setOwnerId(product.getOwnerId());
            rental.setBorrowerId(borrowerId);
            rental.setDurationValue(duration);
            rental.setDurationUnit(unit);
            rental.setTotalCost(cost);
            rental.setDeposit(deposit);
            rental.setStatus(sessionManager.isAutoAcceptEnabled() ? RentalStatus.CONFIRMED : RentalStatus.REQUESTED);
            long now = System.currentTimeMillis();
            rental.setRequestedAt(now);
            if (sessionManager.isAutoAcceptEnabled()) {
                rental.setConfirmedAt(now);
            }
            rental.setQrToken(UUID.randomUUID().toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT));
            rental.setQrCreatedAt(now);
            rental.setUrgent(isUrgent);

            rentalRepository.createRental(rental, rentalId -> {
                if (rentalId <= 0) {
                    requestError.setValue("This item already has an active or pending booking (FR-20).");
                } else {
                    requestSuccess.setValue(rentalId);
                }
            });
        });
    }
}
