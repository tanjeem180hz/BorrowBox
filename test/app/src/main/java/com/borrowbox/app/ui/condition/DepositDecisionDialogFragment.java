package com.borrowbox.app.ui.condition;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.borrowbox.app.R;
import com.borrowbox.app.data.repository.NotificationRepository;
import com.borrowbox.app.model.NotificationModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;
import java.util.Locale;

/**
 * Interactive bottom sheet dialog allowing owners to settle security deposit refunds with quick presets and custom sliders.
 * Authored by Mst. Tasnim Binty Ekram (252-15-074)
 */
public class DepositDecisionDialogFragment extends BottomSheetDialogFragment {

    private static final String ARG_RENTAL_ID = "arg_rental_id";
    private static final String ARG_DEPOSIT_AMOUNT = "arg_deposit_amount";

    private long rentalId = 1L;
    private double depositAmount = 200.0;

    private TextView tvDialogDepositInfo;
    private TextView tvSliderLabel;
    private TextView tvBreakdownBorrower;
    private TextView tvBreakdownOwner;
    private Slider sliderDepositRefund;
    private MaterialButton btnSettleDeposit;
    private MaterialButton btnCancelDepositDialog;
    private MaterialButton btnPreset100, btnPreset75, btnPreset50, btnPreset0;

    public static DepositDecisionDialogFragment newInstance(long rentalId, double depositAmount) {
        DepositDecisionDialogFragment fragment = new DepositDecisionDialogFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_RENTAL_ID, rentalId);
        args.putDouble(ARG_DEPOSIT_AMOUNT, depositAmount);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_deposit_decision, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            rentalId = getArguments().getLong(ARG_RENTAL_ID, 1L);
            depositAmount = getArguments().getDouble(ARG_DEPOSIT_AMOUNT, 200.0);
        }

        initViews(view);
        setupListeners();
        updateBreakdown(100);
    }

    private void initViews(View view) {
        tvDialogDepositInfo = view.findViewById(R.id.tvDialogDepositInfo);
        tvSliderLabel = view.findViewById(R.id.tvSliderLabel);
        tvBreakdownBorrower = view.findViewById(R.id.tvBreakdownBorrower);
        tvBreakdownOwner = view.findViewById(R.id.tvBreakdownOwner);
        sliderDepositRefund = view.findViewById(R.id.sliderDepositRefund);
        btnSettleDeposit = view.findViewById(R.id.btnSettleDeposit);
        btnCancelDepositDialog = view.findViewById(R.id.btnCancelDepositDialog);

        btnPreset100 = view.findViewById(R.id.btnPreset100);
        btnPreset75 = view.findViewById(R.id.btnPreset75);
        btnPreset50 = view.findViewById(R.id.btnPreset50);
        btnPreset0 = view.findViewById(R.id.btnPreset0);

        tvDialogDepositInfo.setText(String.format(Locale.US, "Escrow Security Deposit: ৳ %.2f", depositAmount));
    }

    private void setupListeners() {
        sliderDepositRefund.addOnChangeListener((slider, value, fromUser) -> updateBreakdown((int) value));

        btnPreset100.setOnClickListener(v -> sliderDepositRefund.setValue(100f));
        btnPreset75.setOnClickListener(v -> sliderDepositRefund.setValue(75f));
        btnPreset50.setOnClickListener(v -> sliderDepositRefund.setValue(50f));
        btnPreset0.setOnClickListener(v -> sliderDepositRefund.setValue(0f));

        btnSettleDeposit.setOnClickListener(v -> confirmSettlement());
        btnCancelDepositDialog.setOnClickListener(v -> dismiss());
    }

    private void updateBreakdown(int percent) {
        double refund = (depositAmount * percent) / 100.0;
        double ownerClaim = depositAmount - refund;

        tvSliderLabel.setText(String.format(Locale.US, "Borrower Refund Amount: ৳ %.2f (%d%%)", refund, percent));
        tvBreakdownBorrower.setText(String.format(Locale.US, "💸 Refund to Borrower: ৳ %.2f (%d%%)", refund, percent));
        tvBreakdownOwner.setText(String.format(Locale.US, "🛡️ Claim to Owner: ৳ %.2f (%d%%)", ownerClaim, 100 - percent));
    }

    private void confirmSettlement() {
        int percent = (int) sliderDepositRefund.getValue();
        double refund = (depositAmount * percent) / 100.0;

        NotificationRepository.getInstance(requireContext()).sendNotification(
                1L,
                "Security Deposit Settled",
                "Escrow settlement completed for Rental #" + rentalId + ". Refund: ৳" + String.format(Locale.US, "%.2f", refund),
                NotificationModel.DEEP_LINK_RENTAL_DETAILS
        );

        Toast.makeText(requireContext(), "Deposit settlement confirmed!", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
