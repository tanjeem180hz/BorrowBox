package com.borrowbox.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.borrowbox.R;
import com.borrowbox.model.Student;

/**
 * Register Activity for Student Sign-Up with Validation & University Email Check.
 * Part of Member 01 (User Authentication & Trust System) - Chandan Acharjee Himel (252-15-891)
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etStudentId, etPhone, etPassword, etBatch, etSemester;
    private Spinner spinnerDepartment;
    private Button btnRegister;
    private TextView tvLoginRedirect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName = findViewById(R.id.etRegFullName);
        etEmail = findViewById(R.id.etRegEmail);
        etStudentId = findViewById(R.id.etRegStudentId);
        etPhone = findViewById(R.id.etRegPhone);
        etPassword = findViewById(R.id.etRegPassword);
        etBatch = findViewById(R.id.etRegBatch);
        etSemester = findViewById(R.id.etRegSemester);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginRedirect = findViewById(R.id.tvLoginRedirect);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptRegistration();
            }
        });

        tvLoginRedirect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void attemptRegistration() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String batch = etBatch.getText().toString().trim();
        String semester = etSemester.getText().toString().trim();
        String department = spinnerDepartment.getSelectedItem() != null ? spinnerDepartment.getSelectedItem().toString() : "CSE";

        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full name is required");
            return;
        }

        if (TextUtils.isEmpty(email) || !email.endsWith("@diu.edu.bd")) {
            etEmail.setError("Valid DIU university email required (@diu.edu.bd)");
            return;
        }

        if (TextUtils.isEmpty(studentId)) {
            etStudentId.setError("Student ID is required (e.g., 252-15-891)");
            return;
        }

        if (TextUtils.isEmpty(phone) || phone.length() < 11) {
            etPhone.setError("Valid mobile number required");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        // Create Student object (OOP model)
        Student newStudent = new Student(
                "USER_" + studentId,
                fullName,
                email,
                phone,
                studentId,
                department,
                batch,
                semester
        );

        Toast.makeText(this, "Registration Successful! Welcome " + fullName, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(RegisterActivity.this, ProfileActivity.class);
        intent.putExtra("STUDENT_ID", studentId);
        intent.putExtra("USER_EMAIL", email);
        startActivity(intent);
        finish();
    }
}
