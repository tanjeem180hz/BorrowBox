package com.borrowbox.app.ui.product;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.borrowbox.app.R;
import com.borrowbox.app.databinding.FragmentProductDetailsBinding;
import com.borrowbox.app.model.PriceUnit;
import com.borrowbox.app.model.Product;
import com.borrowbox.app.util.CurrencyUtils;
import com.borrowbox.app.util.ProductImageHelper;

public class ProductDetailsFragment extends Fragment {

    private FragmentProductDetailsBinding binding;
    private ProductDetailsViewModel viewModel;
    private Product currentProduct;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProductDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProductDetailsViewModel.class);

        // Automatic display cutout (notch/punch-hole) and bottom navigation cutout adaptation
        com.borrowbox.app.util.EdgeToEdgeHelper.applyTopCutout(binding.getRoot());
        com.borrowbox.app.util.EdgeToEdgeHelper.applyBottomCutout(binding.layoutBottomActions);

        // Functional Back Button
        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        long productId = getArguments() != null ? getArguments().getLong("product_id", 1L) : 1L;

        viewModel.getProductLive(productId).observe(getViewLifecycleOwner(), product -> {
            if (product != null) {
                currentProduct = product;
                binding.imgHero.setImageResource(ProductImageHelper.getDrawableResForProduct(product));
                binding.tvTitle.setText(product.getName());
                String unit = product.getPriceUnit() == PriceUnit.DAY ? "/day" : "/h";
                binding.tvPriceTag.setText(CurrencyUtils.format(product.getPrice()) + unit);
                binding.tvSecurityDeposit.setText(CurrencyUtils.format(product.getSecurityDeposit()));
                binding.tvCondition.setText(product.getCondition() + " condition");
                binding.tvDescription.setText(product.getDescription());

                // Campus Pickup Location & Real Walking Distance
                com.borrowbox.app.data.local.SessionManager sessionManager =
                        new com.borrowbox.app.data.local.SessionManager(requireContext());
                float[] distResults = new float[1];
                android.location.Location.distanceBetween(
                        sessionManager.getUserLatitude(), sessionManager.getUserLongitude(),
                        product.getLatitude(), product.getLongitude(),
                        distResults
                );
                int distMeters = Math.max(15, Math.round(distResults[0]));
                int walkMins = Math.max(1, (int) Math.ceil(distMeters / 80.0));
                String distDisplay = distMeters < 1000
                        ? distMeters + "m away • ~" + walkMins + " min walk"
                        : String.format(java.util.Locale.ROOT, "%.1fkm away • ~%d min walk", distMeters / 1000.0, walkMins);

                binding.tvDetailLocationName.setText(product.getLocationName());
                binding.tvDetailLocationDist.setText(distDisplay);

                View.OnClickListener navigateToMapListener = v -> {
                    Bundle mapArgs = new Bundle();
                    mapArgs.putDouble("target_lat", product.getLatitude());
                    mapArgs.putDouble("target_lon", product.getLongitude());
                    mapArgs.putString("target_title", product.getLocationName());
                    mapArgs.putString("target_details", product.getName());
                    Navigation.findNavController(v).navigate(R.id.nav_map, mapArgs);
                };
                binding.btnViewOnMap.setOnClickListener(navigateToMapListener);
                binding.cardPickupLocation.setOnClickListener(navigateToMapListener);

                if (product.isAvailable()) {
                    binding.dotStatus.setBackgroundResource(R.drawable.dot_green);
                    binding.tvAvailability.setText("Available for borrow");
                    binding.tvAvailability.setTextColor(ContextCompat.getColor(requireContext(), R.color.success));
                } else {
                    binding.dotStatus.setBackgroundResource(R.drawable.dot_gray);
                    binding.tvAvailability.setText("Currently rented");
                    binding.tvAvailability.setTextColor(ContextCompat.getColor(requireContext(), R.color.muted));
                }

                // Update duration calculation
                viewModel.setDuration(2, product);

                // Fetch owner details
                viewModel.getOwnerLive(product.getOwnerId()).observe(getViewLifecycleOwner(), owner -> {
                    if (owner != null) {
                        binding.tvOwnerName.setText(owner.getName());
                        binding.tvOwnerAvatar.setText(owner.getName().substring(0, 1));
                        binding.tvOwnerRating.setText("⭐ " + owner.getRatingAverage() + " • " + owner.getDepartment());
                        boolean trustedPeer = com.borrowbox.app.domain.TrustScoreEngine
                                .isTrustedCampusPeer(owner.getTrustScore(), owner.getCompletedRentals());
                        binding.tvOwnerTrust.setText(trustedPeer
                                ? "Trust " + owner.getTrustScore() + "% • Trusted Peer"
                                : "Trust " + owner.getTrustScore() + "%");

                        binding.cardOwner.setOnClickListener(v -> showPublicStudentProfileDialog(owner));

                        String firstName = owner.getName().split(" ")[0];
                        String defaultPrompt = getString(R.string.messenger_default_inquiry, firstName);
                        binding.etMessengerPrompt.setText(defaultPrompt);
                    }
                });

                // Check ownership and availability
                if (product.getOwnerId() == viewModel.getLoggedInUserId()) {
                    binding.btnRequestRental.setEnabled(false);
                    binding.tvRequestStatusMsg.setText(R.string.product_request_owner_warning);
                    binding.tvRequestStatusMsg.setVisibility(View.VISIBLE);
                    binding.cardMessenger.setVisibility(View.GONE);
                    binding.btnMessageOwner.setVisibility(View.GONE);
                } else if (!product.isAvailable()) {
                    binding.btnRequestRental.setEnabled(false);
                    binding.tvRequestStatusMsg.setText(R.string.product_request_unavailable);
                    binding.tvRequestStatusMsg.setVisibility(View.VISIBLE);
                    binding.cardMessenger.setVisibility(View.VISIBLE);
                    binding.btnMessageOwner.setVisibility(View.VISIBLE);
                } else {
                    binding.btnRequestRental.setEnabled(true);
                    binding.tvRequestStatusMsg.setVisibility(View.GONE);
                    binding.cardMessenger.setVisibility(View.VISIBLE);
                    binding.btnMessageOwner.setVisibility(View.VISIBLE);
                }
            }
        });

        // Wire up Facebook Messenger Actions
        binding.btnOpenChat.setOnClickListener(v -> openMessengerChat(null));
        binding.btnMessageOwner.setOnClickListener(v -> openMessengerChat(null));
        binding.btnMessengerSendPrompt.setOnClickListener(v -> {
            String prompt = binding.etMessengerPrompt.getText() != null
                    ? binding.etMessengerPrompt.getText().toString().trim() : "";
            openMessengerChat(prompt);
        });
        binding.detailChipAvailable.setOnClickListener(v ->
                openMessengerChat(binding.detailChipAvailable.getText().toString()));
        binding.detailChipMeet.setOnClickListener(v ->
                openMessengerChat(binding.detailChipMeet.getText().toString()));
        binding.detailChipPickup.setOnClickListener(v ->
                openMessengerChat(binding.detailChipPickup.getText().toString()));

        viewModel.getCalculatedCost().observe(getViewLifecycleOwner(), cost -> {
            if (cost != null) {
                binding.tvTotalCalculated.setText(CurrencyUtils.format(cost));
            }
        });

        // Duration chips
        binding.chipGroupDuration.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty() || currentProduct == null) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_1h) viewModel.setDuration(1, PriceUnit.HOUR, currentProduct);
            else if (id == R.id.chip_2h) viewModel.setDuration(2, PriceUnit.HOUR, currentProduct);
            else if (id == R.id.chip_3h) viewModel.setDuration(3, PriceUnit.HOUR, currentProduct);
            else if (id == R.id.chip_6h) viewModel.setDuration(6, PriceUnit.HOUR, currentProduct);
            else if (id == R.id.chip_1d) viewModel.setDuration(1, PriceUnit.DAY, currentProduct);
        });

        // Long-press hero image or card to toggle Wishlist bookmark (FR-17)
        binding.imgHero.setOnLongClickListener(v -> {
            viewModel.toggleWishlist(productId);
            return true;
        });
        viewModel.isBookmarkedLive(productId).observe(getViewLifecycleOwner(), count -> {
            if (count != null && count > 0) {
                binding.tvCondition.setText(currentProduct != null ? currentProduct.getCondition() + " condition • ★ Saved" : "★ Saved");
            }
        });

        binding.btnRequestRental.setOnClickListener(v -> {
            if (currentProduct != null) {
                binding.btnRequestRental.setEnabled(false);
                binding.btnRequestRental.setText("Processing...");
                viewModel.requestRental(currentProduct, false);
            }
        });

        viewModel.getRequestError().observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) {
                binding.btnRequestRental.setEnabled(true);
                binding.btnRequestRental.setText(R.string.product_request_button);
                com.google.android.material.snackbar.Snackbar.make(view, err, com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getRequestSuccess().observe(getViewLifecycleOwner(), rentalId -> {
            if (rentalId != null) {
                Bundle args = new Bundle();
                args.putLong("rental_id", rentalId);
                Navigation.findNavController(view).navigate(R.id.rentalConfirmedFragment, args);
            }
        });
    }

    private void openMessengerChat(String initialMsg) {
        if (currentProduct == null || getView() == null) return;
        Bundle args = new Bundle();
        args.putLong("product_id", currentProduct.getId());
        args.putLong("owner_id", currentProduct.getOwnerId());
        if (initialMsg != null && !initialMsg.trim().isEmpty()) {
            args.putString("initial_message", initialMsg.trim());
        }
        Navigation.findNavController(requireView()).navigate(R.id.messengerChatFragment, args);
    }

    private void showPublicStudentProfileDialog(@NonNull com.borrowbox.app.model.Student owner) {
        boolean trustedPeer = com.borrowbox.app.domain.TrustScoreEngine
                .isTrustedCampusPeer(owner.getTrustScore(), owner.getCompletedRentals());
        String verifiedBadge = owner.isVerified() ? "Verified DIU Student" : "Pending Verification";
        String peerBadge = trustedPeer ? "\nBadge: Trusted Campus Peer" : "";
        String phoneDisplay = owner.isPhoneVisible() && !owner.getPhone().isEmpty()
                ? owner.getPhone()
                : "Hidden by student privacy settings";
        String msg = "Name: " + owner.getName()
                + "\nStudent ID: " + owner.getStudentId() + " (" + verifiedBadge + ")"
                + "\nUniversity: " + owner.getUniversity()
                + "\nDepartment: " + owner.getDepartment() + " • Batch " + owner.getBatch() + " (" + owner.getSemester() + ")"
                + "\nTrust Score: " + owner.getTrustScore() + "/100" + peerBadge
                + "\nRating: " + String.format(java.util.Locale.US, "%.1f", owner.getRatingAverage())
                + " ★ (" + owner.getRatingCount() + " reviews)"
                + "\nCompleted Sessions: " + owner.getCompletedRentals()
                + "\nPhone: " + phoneDisplay;
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Student Public Profile")
                .setMessage(msg)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
