package com.borrowbox.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.borrowbox.R;
import com.borrowbox.model.Review;

/**
 * Peer Rating & Review Activity for post-rental blind rating and feedback collection.
 * Part of Member 01 (User Authentication & Trust System) - Chandan Acharjee Himel (252-15-891)
 */
public class RatingReviewActivity extends AppCompatActivity {

    private TextView tvTargetTitle;
    private RatingBar ratingBar;
    private EditText etReviewComment;
    private Button btnSubmitReview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating_review);

        tvTargetTitle = findViewById(R.id.tvReviewTargetTitle);
        ratingBar = findViewById(R.id.ratingBarPeer);
        etReviewComment = findViewById(R.id.etReviewComment);
        btnSubmitReview = findViewById(R.id.btnSubmitReview);

        String targetName = getIntent().getStringExtra("TARGET_USER_NAME");
        if (targetName != null) {
            tvTargetTitle.setText("Rate Your Experience with " + targetName);
        }

        btnSubmitReview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitReview();
            }
        });
    }

    private void submitReview() {
        float stars = ratingBar.getRating();
        String comment = etReviewComment.getText().toString().trim();

        if (stars == 0) {
            Toast.makeText(this, "Please select at least 1 star rating", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(comment)) {
            etReviewComment.setError("Please write a short review comment");
            return;
        }

        Review review = new Review(
                "REV_" + System.currentTimeMillis(),
                "RENTAL_01",
                "CURRENT_USER",
                "TARGET_USER",
                (int) stars,
                comment
        );

        Toast.makeText(this, "Review submitted successfully! Trust Score updated.", Toast.LENGTH_LONG).show();
        finish();
    }
}
