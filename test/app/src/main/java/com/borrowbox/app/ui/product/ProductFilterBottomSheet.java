package com.borrowbox.app.ui.product;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.DialogProductFilterBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * ProductFilterBottomSheet - Advanced filtering for Product Catalog (Member 02 Assignment).
 * Allows filtering by price range, condition, and sorting preferences.
 */
public class ProductFilterBottomSheet extends BottomSheetDialogFragment {

    public static final int SORT_NEWEST = 0;
    public static final int SORT_PRICE_LOW_HIGH = 1;
    public static final int SORT_PRICE_HIGH_LOW = 2;

    public interface OnFilterAppliedListener {
        void onFilterApplied(double minPrice, double maxPrice, String condition, int sortOrder);
    }

    private DialogProductFilterBinding binding;
    private OnFilterAppliedListener listener;

    public void setOnFilterAppliedListener(OnFilterAppliedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogProductFilterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnResetFilters.setOnClickListener(v -> {
            binding.etMinPrice.setText("");
            binding.etMaxPrice.setText("");
            binding.chipConditionAny.setChecked(true);
            binding.rbSortNewest.setChecked(true);
        });

        binding.btnApplyFilters.setOnClickListener(v -> {
            double minPrice = 0.0;
            double maxPrice = Double.MAX_VALUE;

            String minStr = binding.etMinPrice.getText() != null ? binding.etMinPrice.getText().toString().trim() : "";
            String maxStr = binding.etMaxPrice.getText() != null ? binding.etMaxPrice.getText().toString().trim() : "";

            if (!minStr.isEmpty()) {
                try { minPrice = Double.parseDouble(minStr); } catch (NumberFormatException ignored) {}
            }
            if (!maxStr.isEmpty()) {
                try { maxPrice = Double.parseDouble(maxStr); } catch (NumberFormatException ignored) {}
            }

            String condition = "Any";
            int checkedChipId = binding.chipGroupCondition.getCheckedChipId();
            if (checkedChipId == R.id.chip_condition_excellent) {
                condition = "Excellent";
            } else if (checkedChipId == R.id.chip_condition_good) {
                condition = "Good";
            } else if (checkedChipId == R.id.chip_condition_fair) {
                condition = "Fair";
            }

            int sortOrder = SORT_NEWEST;
            int checkedRadioId = binding.rgSort.getCheckedRadioButtonId();
            if (checkedRadioId == R.id.rb_sort_price_low) {
                sortOrder = SORT_PRICE_LOW_HIGH;
            } else if (checkedRadioId == R.id.rb_sort_price_high) {
                sortOrder = SORT_PRICE_HIGH_LOW;
            }

            if (listener != null) {
                listener.onFilterApplied(minPrice, maxPrice, condition, sortOrder);
            }
            dismiss();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
