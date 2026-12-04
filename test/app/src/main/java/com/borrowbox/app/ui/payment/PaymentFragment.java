package com.borrowbox.app.ui.payment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.borrowbox.app.R;
import com.borrowbox.app.data.repository.PaymentRepository;
import com.borrowbox.app.data.repository.RentalRepository;
import com.borrowbox.app.data.repository.RepositoryProvider;
import com.borrowbox.app.databinding.FragmentPaymentBinding;
import com.borrowbox.app.domain.DefaultLateFeePolicy;
import com.borrowbox.app.domain.LateFeePolicy;
import com.borrowbox.app.model.Payment;
import com.borrowbox.app.model.Rental;
import com.borrowbox.app.util.CurrencyUtils;
import com.google.android.material.snackbar.Snackbar;

public class PaymentFragment extends Fragment {

    private FragmentPaymentBinding binding;
    private Rental currentRental;
    private final LateFeePolicy lateFeePolicy = new DefaultLateFeePolicy();
    private long rentalId = 1L;
    private int finalTotal = 240;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPaymentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Automatic display cutout (notch) and bottom navigation cutout adaptation
        com.borrowbox.app.util.EdgeToEdgeHelper.applyTopCutout(binding.getRoot());
        com.borrowbox.app.util.EdgeToEdgeHelper.applyBottomCutout(binding.btnPay);

        if (getArguments() != null) {
            rentalId = getArguments().getLong("rental_id", 1L);
        }

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        RentalRepository rentalRepository = RepositoryProvider.getInstance(requireContext()).getRentalRepository();
        rentalRepository.getRentalByIdLive(rentalId).observe(getViewLifecycleOwner(), rental -> {
            if (rental != null) {
                currentRental = rental;
                int rentalCost = rental.getTotalCost() > 0 ? rental.getTotalCost() : 40;
                int deposit = rental.getDeposit() > 0 ? rental.getDeposit() : 200;

                int lateFee = 0;
                if (rental.getReturnedAt() > rental.getEndAt() && rental.getEndAt() > 0) {
                    lateFee = lateFeePolicy.calculateLateFee(rental.getReturnedAt() - rental.getEndAt());
                }

                finalTotal = rentalCost + deposit + lateFee;

                binding.tvCostRental.setText(CurrencyUtils.format(rentalCost));
                binding.tvCostDeposit.setText(CurrencyUtils.format(deposit));
                binding.tvCostLate.setText(CurrencyUtils.format(lateFee));
                binding.tvCostTotal.setText(CurrencyUtils.format(finalTotal));
            }
        });

        binding.btnPay.setOnClickListener(v -> {
            com.borrowbox.app.domain.payment.Payable payable;
            if (binding.rbBkash.isChecked()) {
                payable = new com.borrowbox.app.domain.payment.BkashSimulator();
            } else if (binding.rbNagad.isChecked()) {
                payable = new com.borrowbox.app.domain.payment.NagadSimulator();
            } else {
                payable = new com.borrowbox.app.domain.payment.CashRecord();
            }

            int rentalCost = (currentRental != null && currentRental.getTotalCost() > 0) ? currentRental.getTotalCost() : 40;
            int deposit = (currentRental != null && currentRental.getDeposit() > 0) ? currentRental.getDeposit() : 200;
            int lateFee = 0;
            if (currentRental != null && currentRental.getReturnedAt() > currentRental.getEndAt() && currentRental.getEndAt() > 0) {
                lateFee = lateFeePolicy.calculateLateFee(currentRental.getReturnedAt() - currentRental.getEndAt());
            }
            int depositRefund = Math.max(0, deposit - lateFee);
            int netPaid = rentalCost + lateFee;

            try {
                String txnId = payable.pay(finalTotal, "RENTAL-" + rentalId);
                String refundRef = payable.refund(depositRefund, "DEPOSIT-REFUND-" + rentalId);

                PaymentRepository paymentRepository = RepositoryProvider.getInstance(requireContext()).getPaymentRepository();
                long userId = currentRental != null ? currentRental.getBorrowerId() : 1L;
                long now = System.currentTimeMillis();

                Payment payment = new Payment(0, rentalId, userId, netPaid, "RENTAL_SETTLEMENT",
                        payable.getMethodName(), "COMPLETED", now);
                paymentRepository.insertPayment(payment);

                if (currentRental != null) {
                    currentRental.setLateFee(lateFee);
                    currentRental.setSettled(true);
                    currentRental.setTransactionId(txnId);
                    rentalRepository.updateRental(currentRental);
                }

                String invoice = "Transaction ID: " + txnId
                        + "\nMethod: " + payable.getMethodName()
                        + "\nBase Rental Fee: " + CurrencyUtils.format(rentalCost)
                        + "\nLate Fee: " + CurrencyUtils.format(lateFee)
                        + "\nDeposit Held: " + CurrencyUtils.format(deposit)
                        + "\nDeposit Refunded: " + CurrencyUtils.format(depositRefund)
                        + " (" + refundRef + ")"
                        + "\nNet Paid: " + CurrencyUtils.format(netPaid);

                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Itemised Settlement Invoice")
                        .setMessage(invoice)
                        .setCancelable(false)
                        .setPositiveButton("Rate Experience", (d, w) -> {
                            Bundle args = new Bundle();
                            args.putLong("rental_id", rentalId);
                            Navigation.findNavController(view).navigate(R.id.ratingFragment, args);
                        })
                        .show();
            } catch (com.borrowbox.app.domain.exception.PaymentFailedException ex) {
                Snackbar.make(view, ex.getMessage() != null ? ex.getMessage() : "Payment failed", Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
