package com.borrowbox.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.borrowbox.R;
import com.borrowbox.model.Student;
import com.borrowbox.utils.TrustScoreEngine;

/**
 * Student Profile Activity displaying Trust Score, Badges, Stats, and Privacy Settings.
 * Part of Member 01 (User Authentication & Trust System) - Chandan Acharjee Himel (252-15-891)
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentIdEmail, tvDeptBatch, tvTrustScore, tvTrustBadge, tvStarRating, tvSessionsCount, tvPhoneDisplay;
    private Switch switchPhonePrivacy;
    private Button btnUploadAvatar, btnOpenRatingScreen, btnLogout;
    private Student currentStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvStudentName = findViewById(R.id.tvProfileName);
        tvStudentIdEmail = findViewById(R.id.tvProfileIdEmail);
        tvDeptBatch = findViewById(R.id.tvProfileDeptBatch);
        tvTrustScore = findViewById(R.id.tvProfileTrustScore);
        tvTrustBadge = findViewById(R.id.tvProfileTrustBadge);
        tvStarRating = findViewById(R.id.tvProfileStarRating);
        tvSessionsCount = findViewById(R.id.tvProfileSessionsCount);
        tvPhoneDisplay = findViewById(R.id.tvProfilePhone);
        switchPhonePrivacy = findViewById(R.id.switchPhonePrivacy);
        btnUploadAvatar = findViewById(R.id.btnUploadAvatar);
        btnOpenRatingScreen = findViewById(R.id.btnOpenRatingScreen);
        btnLogout = findViewById(R.id.btnLogout);

        // Initialize mock student object representing Chandan Acharjee Himel (Member 01)
        currentStudent = new Student(
                "USER_252_15_891",
                "Chandan Acharjee Himel",
                "himel15-891@diu.edu.bd",
                "01712345678",
                "252-15-891",
                "Department of Computer Science & Engineering (CSE)",
                "52",
                "5th"
        );
        currentStudent.setTrustScore(92);
        currentStudent.setCompletedSessions(14);
        currentStudent.setStarRating(4.9);

        bindStudentData();

        switchPhonePrivacy.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                currentStudent.setPhoneVisible(isChecked);
                if (isChecked) {
                    tvPhoneDisplay.setText("Phone: " + currentStudent.getPhone() + " (Visible to Peers)");
                    Toast.makeText(ProfileActivity.this, "Phone number visibility enabled", Toast.LENGTH_SHORT).show();
                } else {
                    tvPhoneDisplay.setText("Phone: Hidden (Protected)");
                    Toast.makeText(ProfileActivity.this, "Phone number is now private", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnUploadAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Opening Camera / Gallery for Avatar Upload to Firebase Storage...", Toast.LENGTH_SHORT).show();
            }
        });

        btnOpenRatingScreen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, RatingReviewActivity.class);
                intent.putExtra("TARGET_USER_NAME", currentStudent.getFullName());
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void bindStudentData() {
        tvStudentName.setText(currentStudent.getFullName() + " ✓ (Verified ID)");
        tvStudentIdEmail.setText("ID: " + currentStudent.getStudentId() + " | " + currentStudent.getEmail());
        tvDeptBatch.setText(currentStudent.getDepartment() + " • Batch " + currentStudent.getBatch());
        tvTrustScore.setText(String.valueOf(currentStudent.getTrustScore()));
        tvTrustBadge.setText(TrustScoreEngine.getReliabilityBadgeTitle(currentStudent.getTrustScore()));
        tvStarRating.setText("★ " + currentStudent.getStarRating() + " Rating");
        tvSessionsCount.setText(currentStudent.getCompletedSessions() + " Completed Rentals");

        if (currentStudent.isPhoneVisible()) {
            tvPhoneDisplay.setText("Phone: " + currentStudent.getPhone() + " (Visible to Peers)");
            switchPhonePrivacy.setChecked(true);
        } else {
            tvPhoneDisplay.setText("Phone: Hidden (Protected)");
            switchPhonePrivacy.setChecked(false);
        }
    }
}
