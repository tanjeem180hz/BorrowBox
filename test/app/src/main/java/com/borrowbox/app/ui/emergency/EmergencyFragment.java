package com.borrowbox.app.ui.emergency;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.borrowbox.app.R;
import com.borrowbox.app.data.repository.ProductRepository;
import com.borrowbox.app.data.repository.RentalRepository;
import com.borrowbox.app.data.repository.RepositoryProvider;
import com.borrowbox.app.databinding.FragmentEmergencyBinding;
import com.borrowbox.app.model.Rental;
import com.borrowbox.app.model.RentalStatus;
import com.borrowbox.app.ui.home.ProductAdapter;
import com.google.android.material.snackbar.Snackbar;
import java.util.UUID;

public class EmergencyFragment extends Fragment {

    private FragmentEmergencyBinding binding;
    private ProductAdapter adapter;
    private String selectedKeyword = "Calculator";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEmergencyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Automatic display cutout (notch/punch-hole) adaptation
        com.borrowbox.app.util.EdgeToEdgeHelper.applyTopCutout(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        ProductRepository productRepository = RepositoryProvider.getInstance(requireContext()).getProductRepository();
        RentalRepository rentalRepository = RepositoryProvider.getInstance(requireContext()).getRentalRepository();

        com.borrowbox.app.data.local.SessionManager sessionManager =
                new com.borrowbox.app.data.local.SessionManager(requireContext());

        adapter = new ProductAdapter(product -> {
            long currentUserId = sessionManager.getLoggedInUserId();
            if (sessionManager.isGuest()) {
                Snackbar.make(view, "Sign in to send an Emergency SOS request.", Snackbar.LENGTH_SHORT).show();
                return;
            }
            if (product.getOwnerId() == currentUserId) {
                Snackbar.make(view, "You cannot borrow your own listing.", Snackbar.LENGTH_SHORT).show();
                return;
            }
            if (!product.isAvailable()) {
                Snackbar.make(view, "This item is currently rented out.", Snackbar.LENGTH_SHORT).show();
                return;
            }

            // Send instant URGENT request
            Rental urgentRental = new Rental();
            urgentRental.setProductId(product.getId());
            urgentRental.setOwnerId(product.getOwnerId());
            urgentRental.setBorrowerId(currentUserId);
            urgentRental.setDurationValue(2);
            urgentRental.setDurationUnit(product.getPriceUnit());
            urgentRental.setTotalCost(product.getPrice() * 2);
            urgentRental.setDeposit((int) product.getSecurityDeposit());
            urgentRental.setStatus(RentalStatus.CONFIRMED); // Auto-confirmed for urgent demo
            long now = System.currentTimeMillis();
            urgentRental.setRequestedAt(now);
            urgentRental.setConfirmedAt(now);
            urgentRental.setQrToken(UUID.randomUUID().toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT));
            urgentRental.setQrCreatedAt(now);
            urgentRental.setUrgent(true);

            rentalRepository.createRental(urgentRental, rentalId -> {
                if (rentalId <= 0) {
                    Snackbar.make(view, "This item already has an active or pending booking.", Snackbar.LENGTH_SHORT).show();
                    return;
                }
                Snackbar.make(view, "Urgent Request Confirmed! Ready for handover.", Snackbar.LENGTH_SHORT).show();
                Bundle args = new Bundle();
                args.putLong("rental_id", rentalId);
                Navigation.findNavController(view).navigate(R.id.rentalConfirmedFragment, args);
            });
        });

        binding.recyclerEmergency.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerEmergency.setAdapter(adapter);

        filterEmergencyList(selectedKeyword);

        binding.chipGroupEmergency.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_calculator) selectedKeyword = "Calculator";
            else if (id == R.id.chip_charger) selectedKeyword = "Charger";
            else if (id == R.id.chip_powerbank) selectedKeyword = "Power";
            else if (id == R.id.chip_hdmi) selectedKeyword = "HDMI";
            filterEmergencyList(selectedKeyword);
        });

        binding.btnBroadcastSos.setOnClickListener(v -> broadcastEmergencySos(sessionManager));
        binding.btnViewSosFeed.setOnClickListener(v -> showActiveSosDialog(sessionManager));
    }

    private void broadcastEmergencySos(com.borrowbox.app.data.local.SessionManager sessionManager) {
        if (sessionManager.isGuest()) {
            Snackbar.make(requireView(), "Sign in to broadcast an SOS request.", Snackbar.LENGTH_SHORT).show();
            return;
        }
        long uid = sessionManager.getLoggedInUserId();
        String zone = sessionManager.getUserLocationName();
        com.borrowbox.app.util.AppExecutors.getInstance().diskIO().execute(() -> {
            com.borrowbox.app.data.local.AppDatabase db =
                    RepositoryProvider.getInstance(requireContext()).getDatabase();
            com.borrowbox.app.model.Student me = db.studentDao().getStudentById(uid);
            String myName = me != null ? me.getName() : "DIU Student";
            long now = System.currentTimeMillis();
            db.emergencyRequestDao().expireOldSosRequests(now);

            com.borrowbox.app.model.EmergencyRequest sos = new com.borrowbox.app.model.EmergencyRequest(
                    uid, myName, selectedKeyword, selectedKeyword, zone, 500,
                    com.borrowbox.app.model.EmergencyRequest.DEFAULT_VALIDITY_MINUTES, now);
            db.emergencyRequestDao().insert(sos);

            com.borrowbox.app.model.NotificationModel notif = new com.borrowbox.app.model.NotificationModel(
                    "SOS_" + java.util.UUID.randomUUID().toString().substring(0, 8),
                    uid,
                    "Emergency SOS Broadcasted",
                    "Need " + selectedKeyword + " near " + zone + " (valid 30 min).",
                    com.borrowbox.app.model.NotificationModel.DEEP_LINK_MAIN,
                    false,
                    now
            );
            db.notificationDao().insert(notif);

            com.borrowbox.app.util.AppExecutors.getInstance().mainThread().execute(() -> {
                if (getView() != null) {
                    Snackbar.make(getView(), "SOS broadcasted to nearby owners (30-min validity)!", Snackbar.LENGTH_LONG).show();
                }
            });
        });
    }

    private void showActiveSosDialog(com.borrowbox.app.data.local.SessionManager sessionManager) {
        long now = System.currentTimeMillis();
        com.borrowbox.app.data.local.AppDatabase db =
                RepositoryProvider.getInstance(requireContext()).getDatabase();
        com.borrowbox.app.util.AppExecutors.getInstance().diskIO().execute(() -> db.emergencyRequestDao().expireOldSosRequests(now));

        db.emergencyRequestDao().getActiveSosRequestsLive(now).observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) {
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Active SOS Alerts")
                        .setMessage("No active SOS broadcasts right now.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }
            String[] labels = new String[list.size()];
            for (int i = 0; i < list.size(); i++) {
                com.borrowbox.app.model.EmergencyRequest r = list.get(i);
                long minsLeft = Math.max(1, (r.getExpiresAt() - System.currentTimeMillis()) / 60_000L);
                labels[i] = r.getKeyword() + " • " + r.getRequesterName() + " (" + r.getCampusZone() + ", " + minsLeft + "m left)";
            }
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Tap to Accept SOS Broadcast")
                    .setItems(labels, (d, which) -> {
                        com.borrowbox.app.model.EmergencyRequest selected = list.get(which);
                        long ownerId = sessionManager.getLoggedInUserId();
                        if (selected.getRequesterId() == ownerId) {
                            Snackbar.make(requireView(), "You cannot accept your own SOS.", Snackbar.LENGTH_SHORT).show();
                            return;
                        }
                        com.borrowbox.app.util.AppExecutors.getInstance().diskIO().execute(() -> {
                            db.emergencyRequestDao().acceptSosRequest(selected.getId(), ownerId, 0L);
                            com.borrowbox.app.util.AppExecutors.getInstance().mainThread().execute(() -> {
                                if (getView() != null) {
                                    Snackbar.make(getView(), "Accepted SOS from " + selected.getRequesterName() + "!", Snackbar.LENGTH_LONG).show();
                                }
                            });
                        });
                    })
                    .setNegativeButton("Close", null)
                    .show();
        });
    }

    private void filterEmergencyList(String keyword) {
        ProductRepository productRepository = RepositoryProvider.getInstance(requireContext()).getProductRepository();
        productRepository.searchProductsLive(keyword).observe(getViewLifecycleOwner(), products -> {
            adapter.submitList(products);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
