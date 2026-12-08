package com.borrowbox.app.ui.rating;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.borrowbox.app.R;
import com.borrowbox.app.data.local.SessionManager;
import com.borrowbox.app.data.repository.RatingRepository;
import com.borrowbox.app.data.repository.RentalRepository;
import com.borrowbox.app.data.repository.RepositoryProvider;
import com.borrowbox.app.data.repository.UserRepository;
import com.borrowbox.app.databinding.FragmentRatingBinding;
import com.borrowbox.app.domain.TrustScoreEngine;
import com.borrowbox.app.model.Rating;
import com.borrowbox.app.model.Rental;
import com.borrowbox.app.model.Student;
import com.borrowbox.app.ui.common.AnimatedCounter;
import com.google.android.material.snackbar.Snackbar;

public class RatingFragment extends Fragment {

    private FragmentRatingBinding binding;
    private int selectedStars = 5;
    private long rentalId = 1L;
    private Rental currentRental;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRatingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Automatic display cutout (notch) and bottom navigation cutout adaptation
        com.borrowbox.app.util.EdgeToEdgeHelper.applyTopCutout(binding.getRoot());
        com.borrowbox.app.util.EdgeToEdgeHelper.applyBottomCutout(binding.btnSubmitRating);

        if (getArguments() != null) {
            rentalId = getArguments().getLong("rental_id", 1L);
        }

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        RentalRepository rentalRepository = RepositoryProvider.getInstance(requireContext()).getRentalRepository();
        rentalRepository.getRentalByIdLive(rentalId).observe(getViewLifecycleOwner(), rental -> {
            if (rental != null) {
                currentRental = rental;
            }
        });

        // Animated Trust Score 92 -> 94 demo
        AnimatedCounter.animateValue(binding.tvAnimatedTrustScore, 92, 94, "", "");

        setupStarListeners();

        binding.btnSubmitRating.setOnClickListener(v -> submitRating());
    }

    private void setupStarListeners() {
        ImageView[] stars = {binding.star1, binding.star2, binding.star3, binding.star4, binding.star5};
        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i + 1;
            stars[i].setOnClickListener(v -> {
                selectedStars = starIndex;
                for (int j = 0; j < stars.length; j++) {
                    if (j < starIndex) {
                        stars[j].setImageResource(R.drawable.ic_star_filled);
                    } else {
                        stars[j].setImageResource(R.drawable.ic_star_border);
                    }
                }
            });
        }
    }

    private void submitRating() {
        SessionManager sessionManager = new SessionManager(requireContext());
        UserRepository userRepository = RepositoryProvider.getInstance(requireContext()).getUserRepository();
        RatingRepository ratingRepository = RepositoryProvider.getInstance(requireContext()).getRatingRepository();

        long fromUserId = sessionManager.getLoggedInUserId();
        long toUserId = 2L;
        if (currentRental != null) {
            toUserId = (fromUserId == currentRental.getBorrowerId())
                    ? currentRental.getOwnerId()
                    : currentRental.getBorrowerId();
        }

        String written = binding.etWrittenReview.getText() != null
                ? binding.etWrittenReview.getText().toString().trim() : "";
        String chipComment = binding.chipSmooth.isChecked()
                ? getString(R.string.rating_chip_smooth)
                : (binding.chipOntime.isChecked() ? getString(R.string.rating_chip_ontime) : getString(R.string.rating_chip_recommended));
        String comment = !written.isEmpty() ? written : chipComment;

        Rating rating = new Rating(0, rentalId, fromUserId, toUserId, selectedStars, comment, System.currentTimeMillis());

        // Mutual blind review + SRS FR-39 Trust Score update (one-shot on diskIO)
        final long targetId = toUserId;
        com.borrowbox.app.util.AppExecutors.getInstance().diskIO().execute(() -> {
            com.borrowbox.app.data.local.AppDatabase db =
                    RepositoryProvider.getInstance(requireContext()).getDatabase();
            java.util.List<Rating> existing = db.ratingDao().getRatingsForRentalSync(rentalId);
            boolean peerRated = false;
            if (existing != null) {
                for (Rating r : existing) {
                    if (r.getFromUserId() != fromUserId) {
                        peerRated = true;
                        break;
                    }
                }
            }
            rating.setRevealed(peerRated);
            db.ratingDao().insert(rating);
            if (peerRated) {
                db.ratingDao().revealRatingsForRental(rentalId);
            }

            Student student = db.studentDao().getStudentById(targetId);
            if (student != null) {
                int newCompletions = student.getCompletedRentals() + 1;
                int newRatingCount = student.getRatingCount() + 1;
                double newAvg = ((student.getRatingAverage() * student.getRatingCount()) + selectedStars) / newRatingCount;

                int updatedScore = TrustScoreEngine.calculateSrsTrustScore(
                        newCompletions, newAvg, student.getLateReturnsCount(), student.getDisputePenaltiesCount());

                student.setTrustScore(updatedScore);
                student.setCompletedRentals(newCompletions);
                student.setRatingAverage(Math.round(newAvg * 10.0) / 10.0);
                student.setRatingCount(newRatingCount);

                userRepository.updateStudent(student);
            }
        });

        if (getView() != null) {
            Snackbar.make(getView(), "Review submitted! Revealed once both parties complete blind review.", Snackbar.LENGTH_LONG).show();
            Navigation.findNavController(getView()).navigate(R.id.nav_rentals);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
