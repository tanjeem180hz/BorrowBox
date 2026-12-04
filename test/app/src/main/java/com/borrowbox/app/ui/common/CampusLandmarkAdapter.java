package com.borrowbox.app.ui.common;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.borrowbox.app.databinding.ItemCampusLandmarkBinding;
import com.borrowbox.app.model.CampusLocation;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CampusLandmarkAdapter extends RecyclerView.Adapter<CampusLandmarkAdapter.ViewHolder> {

    public interface OnLandmarkSelectedListener {
        void onLandmarkSelected(CampusLocation location);
    }

    private final List<CampusLocation> allItems;
    private final List<CampusLocation> displayedItems;
    private final OnLandmarkSelectedListener listener;

    public CampusLandmarkAdapter(List<CampusLocation> items, OnLandmarkSelectedListener listener) {
        this.allItems = new ArrayList<>(items);
        this.displayedItems = new ArrayList<>(items);
        this.listener = listener;
    }

    public void filter(String query) {
        displayedItems.clear();
        if (query == null || query.trim().isEmpty()) {
            displayedItems.addAll(allItems);
        } else {
            String lower = query.trim().toLowerCase(Locale.ROOT);
            for (CampusLocation loc : allItems) {
                if (loc.getName().toLowerCase(Locale.ROOT).contains(lower)
                        || loc.getDetails().toLowerCase(Locale.ROOT).contains(lower)) {
                    displayedItems.add(loc);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCampusLandmarkBinding binding = ItemCampusLandmarkBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(displayedItems.get(position));
    }

    @Override
    public int getItemCount() {
        return displayedItems.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCampusLandmarkBinding binding;

        ViewHolder(ItemCampusLandmarkBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CampusLocation loc) {
            binding.tvLandmarkName.setText(loc.getName());
            binding.tvLandmarkDesc.setText(loc.getDetails());
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLandmarkSelected(loc);
                }
            });
            binding.tvLandmarkSelect.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLandmarkSelected(loc);
                }
            });
        }
    }
}
