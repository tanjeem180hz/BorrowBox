package com.borrowbox.app.ui.common;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.borrowbox.app.databinding.DialogCampusLocationPickerBinding;
import com.borrowbox.app.model.CampusLocation;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class CampusLocationPickerDialog {

    public interface OnLocationConfirmedListener {
        void onLocationConfirmed(CampusLocation location);
    }

    public static void show(Context context, String initialQuery, OnLocationConfirmedListener listener) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        DialogCampusLocationPickerBinding binding =
                DialogCampusLocationPickerBinding.inflate(LayoutInflater.from(context));
        dialog.setContentView(binding.getRoot());

        CampusLandmarkAdapter adapter = new CampusLandmarkAdapter(
                CampusLocation.getDiuLandmarks(),
                loc -> {
                    dialog.dismiss();
                    if (listener != null) {
                        listener.onLocationConfirmed(loc);
                    }
                }
        );

        binding.recyclerLandmarks.setLayoutManager(new LinearLayoutManager(context));
        binding.recyclerLandmarks.setAdapter(adapter);

        if (initialQuery != null && !initialQuery.trim().isEmpty()
                && !initialQuery.equalsIgnoreCase("Daffodil Smart City Campus")
                && !initialQuery.equalsIgnoreCase("Daffodil International University (DIU)")) {
            binding.etLocationInput.setText(initialQuery.trim());
            adapter.filter(initialQuery.trim());
        } else {
            adapter.filter("");
        }

        binding.etLocationInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.btnApplyLocation.setOnClickListener(v -> {
            String custom = binding.etLocationInput.getText() != null
                    ? binding.etLocationInput.getText().toString().trim() : "";
            if (custom.isEmpty()) {
                Toast.makeText(context, "Please enter a location name", Toast.LENGTH_SHORT).show();
                return;
            }
            CampusLocation loc = CampusLocation.findClosestMatch(custom);
            dialog.dismiss();
            if (listener != null) {
                listener.onLocationConfirmed(loc);
            }
        });

        dialog.show();
    }
}
