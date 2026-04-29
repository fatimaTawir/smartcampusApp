package com.example.smartcampusapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnRegister, btnForgotPassword;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }

        etEmail          = findViewById(R.id.etEmail);
        etPassword       = findViewById(R.id.etPassword);
        btnLogin         = findViewById(R.id.btnLogin);
        btnRegister      = findViewById(R.id.btnRegister);
        btnForgotPassword= findViewById(R.id.btnForgotPassword);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass  = etPassword.getText().toString().trim();
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this,
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(r -> {
                        startActivity(new Intent(this,
                                MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Login failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        });

        btnRegister.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass  = etPassword.getText().toString().trim();
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this,
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 6) {
                Toast.makeText(this,
                        "Password must be at least 6 characters",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.createUserWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(r -> {
                        Toast.makeText(this,
                                "Account created! Welcome!",
                                Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this,
                                MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        });

        btnForgotPassword.setOnClickListener(v -> {
            showForgotPasswordDialog();
        });
    }

    void showForgotPasswordDialog() {
        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);
        builder.setTitle("Reset Password");
        builder.setMessage(
                "Enter your email address and we will " +
                        "send you a password reset link.");

        EditText etResetEmail = new EditText(this);
        etResetEmail.setHint("Your email address");
        etResetEmail.setPadding(50, 20, 50, 20);
        builder.setView(etResetEmail);

        builder.setPositiveButton("Send Reset Link", (d, i) -> {
            String email =
                    etResetEmail.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this,
                        "Please enter your email",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(r ->
                            Toast.makeText(this,
                                    "Reset link sent! Check your email ✅",
                                    Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}