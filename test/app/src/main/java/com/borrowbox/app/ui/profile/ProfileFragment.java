package com.borrowbox.app.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.borrowbox.app.R;
import com.borrowbox.app.databinding.FragmentProfileBinding;
import com.borrowbox.app.ui.common.AnimatedCounter;
import com.google.android.material.snackbar.Snackbar;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;
    private com.borrowbox.app.model.Student activeStudent;

    private final androidx.activity.result.ActivityResultLauncher<String> avatarPickerLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.GetContent(), uri -> {
                if (uri != null && activeStudent != null && isAdded()) {
                    activeStudent.setAvatarUrl(uri.toString());
                    com.borrowbox.app.data.repository.RepositoryProvider.getInstance(requireContext())
                            .getUserRepository().updateStudent(activeStudent);
                    if (getView() != null) {
                        Snackbar.make(getView(), "Avatar photo updated!", Snackbar.LENGTH_SHORT).show();
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        // Automatic top display cutout / notch adaptation
        com.borrowbox.app.util.EdgeToEdgeHelper.applyTopCutout(binding.getRoot());

        viewModel.getCurrentStudentLive().observe(getViewLifecycleOwner(), student -> {
            if (student != null) {
                activeStudent = student;
                String name = student.getName() != null && !student.getName().trim().isEmpty()
                        ? student.getName().trim() : "Student";
                binding.tvStudentName.setText(name);
                binding.tvAvatar.setText(name.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
                String phoneText = student.isPhoneVisible() && !student.getPhone().isEmpty()
                        ? " • " + student.getPhone() : " • Phone Hidden";
                binding.tvStudentMeta.setText("ID: " + student.getStudentId() + " • " + student.getDepartment()
                        + " (" + student.getBatch() + ", " + student.getSemester() + ")" + phoneText);

                boolean isTrustedPeer = com.borrowbox.app.domain.TrustScoreEngine.isTrustedCampusPeer(
                        student.getTrustScore(), student.getCompletedRentals());
                String peerBadge = isTrustedPeer ? " • Trusted Campus Peer ★" : "";
                binding.tvStats.setText(student.getRatingAverage() + " Rating • " + student.getCompletedRentals() + " Completed" + peerBadge);

                // Animate Trust Score
                AnimatedCounter.animateValue(binding.tvTrustScoreValue, 0, student.getTrustScore(), "", "");
                binding.trustProgressView.animateProgress(student.getTrustScore());

                binding.btnEditProfile.setOnClickListener(v -> showEditProfileDialog(student));
                binding.tvAvatar.setOnClickListener(v -> avatarPickerLauncher.launch("image/*"));
            }
        });

        binding.btnFinancialLedger.setOnClickListener(v -> showLedgerAndNotificationsDialog());

        // Demo User Switcher
        binding.btnUserTanjeem.setOnClickListener(v -> switchUser(1L, "Muhammad Tanjeem"));
        binding.btnUserSabbir.setOnClickListener(v -> switchUser(2L, "Md. Sabbir Hossain Shamim"));
        binding.btnUserHimel.setOnClickListener(v -> switchUser(3L, "Chandan Acharjee Himel"));
        binding.btnUserTasnim.setOnClickListener(v -> switchUser(4L, "Mst Tasnim Binty Ekram"));

        binding.btnMyProducts.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.myProductsFragment);
        });

        binding.btnAddProduct.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.addEditProductFragment);
        });

        binding.btnSettings.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.settingsFragment);
        });

        binding.btnLogout.setOnClickListener(v -> {
            viewModel.logout();
            androidx.navigation.NavOptions navOptions = new androidx.navigation.NavOptions.Builder()
                    .setPopUpTo(R.id.nav_graph, true)
                    .build();
            Navigation.findNavController(view).navigate(R.id.loginFragment, null, navOptions);
        });
    }

    private void switchUser(long userId, String name) {
        viewModel.switchDemoUser(userId);
        if (getView() != null) {
            Snackbar.make(getView(), "Switched account to: " + name, Snackbar.LENGTH_SHORT).show();
        }
        if (getActivity() instanceof com.borrowbox.app.MainActivity) {
            ((com.borrowbox.app.MainActivity) getActivity()).updateBottomNavAvatar();
        }
    }

    private void showEditProfileDialog(com.borrowbox.app.model.Student student) {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(requireContext());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        android.widget.EditText etName = new android.widget.EditText(requireContext());
        etName.setHint("Full Name");
        etName.setText(student.getName());
        layout.addView(etName);

        android.widget.EditText etDept = new android.widget.EditText(requireContext());
        etDept.setHint("Department");
        etDept.setText(student.getDepartment());
        layout.addView(etDept);

        android.widget.EditText etBatch = new android.widget.EditText(requireContext());
        etBatch.setHint("Batch (e.g. 65th)");
        etBatch.setText(student.getBatch());
        layout.addView(etBatch);

        android.widget.EditText etSemester = new android.widget.EditText(requireContext());
        etSemester.setHint("Semester (e.g. Spring 2026)");
        etSemester.setText(student.getSemester());
        layout.addView(etSemester);

        android.widget.EditText etPhone = new android.widget.EditText(requireContext());
        etPhone.setHint("Mobile Number");
        etPhone.setText(student.getPhone());
        layout.addView(etPhone);

        androidx.appcompat.widget.SwitchCompat swPhone = new androidx.appcompat.widget.SwitchCompat(requireContext());
        swPhone.setText("Show phone number to peers");
        swPhone.setChecked(student.isPhoneVisible());
        layout.addView(swPhone);

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile & Privacy")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = etName.getText().toString().trim();
                    String newDept = etDept.getText().toString().trim();
                    String newBatch = etBatch.getText().toString().trim();
                    String newSem = etSemester.getText().toString().trim();
                    String newPhone = etPhone.getText().toString().trim();
                    if (!newName.isEmpty()) student.setName(newName);
                    if (!newDept.isEmpty()) student.setDepartment(newDept);
                    if (!newBatch.isEmpty()) student.setBatch(newBatch);
                    if (!newSem.isEmpty()) student.setSemester(newSem);
                    student.setPhone(newPhone);
                    student.setPhoneVisible(swPhone.isChecked());
                    com.borrowbox.app.data.repository.RepositoryProvider.getInstance(requireContext())
                            .getUserRepository().updateStudent(student);
                    if (getView() != null) {
                        Snackbar.make(getView(), "Profile updated!", Snackbar.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton("Change Avatar", (d, w) -> avatarPickerLauncher.launch("image/*"))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLedgerAndNotificationsDialog() {
        String[] options = {
                "Open Notification Centre",
                "Report an Incident / Dispute",
                "View My Dispute Status",
                "View Financial Ledger Summary",
                "View Account Audit Log"
        };
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Account Tools")
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        startActivity(com.borrowbox.app.ui.notifications.NotificationCentreActivity.createIntent(requireContext()));
                    } else if (which == 1) {
                        startActivity(com.borrowbox.app.ui.dispute.ReportIncidentActivity.createIntent(requireContext(), 1L, "Damaged Gear"));
                    } else if (which == 2) {
                        startActivity(new android.content.Intent(requireContext(), com.borrowbox.app.ui.dispute.ReportStatusActivity.class));
                    } else if (which == 3) {
                        com.borrowbox.app.data.repository.RepositoryProvider provider =
                                com.borrowbox.app.data.repository.RepositoryProvider.getInstance(requireContext());
                        long uid = new com.borrowbox.app.data.local.SessionManager(requireContext()).getLoggedInUserId();
                        provider.getPaymentRepository().getPaymentsForUserLive(uid).observe(getViewLifecycleOwner(), payments -> {
                            int totalSpent = 0;
                            int count = payments != null ? payments.size() : 0;
                            if (payments != null) {
                                for (com.borrowbox.app.model.Payment p : payments) {
                                    totalSpent += p.getAmount();
                                }
                            }
                            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                    .setTitle("Financial Ledger")
                                    .setMessage("Completed Transactions: " + count + "\nTotal Settled Amount: ৳" + totalSpent)
                                    .setPositiveButton("OK", null)
                                    .show();
                        });
                    } else {
                        com.borrowbox.app.data.repository.RepositoryProvider provider =
                                com.borrowbox.app.data.repository.RepositoryProvider.getInstance(requireContext());
                        long uid = new com.borrowbox.app.data.local.SessionManager(requireContext()).getLoggedInUserId();
                        provider.getDatabase().auditLogDao().getLogsForUserLive(uid).observe(getViewLifecycleOwner(), logs -> {
                            StringBuilder sb = new StringBuilder();
                            if (logs == null || logs.isEmpty()) {
                                sb.append("No account audit entries recorded yet.");
                            } else {
                                java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault());
                                int limit = Math.min(10, logs.size());
                                for (int i = 0; i < limit; i++) {
                                    com.borrowbox.app.model.AuditLog log = logs.get(i);
                                    sb.append("• [").append(log.getAction()).append("] ")
                                            .append(fmt.format(new java.util.Date(log.getTimestamp())))
                                            .append("\n  ").append(log.getDetails()).append("\n");
                                }
                            }
                            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                    .setTitle("Account Audit Log (FR-08)")
                                    .setMessage(sb.toString().trim())
                                    .setPositiveButton("Close", null)
                                    .show();
                        });
                    }
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
