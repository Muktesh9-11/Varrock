package com.example.miniproject;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class login extends AppCompatActivity {

    private TravelDatabaseHelper dbHelper;
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvLoginTitle, tvRegister, tvForgetPassword;
    private FirebaseAuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


        authService = new FirebaseAuthService(this);
        if (authService.isUserSignedIn()) {
            redirectToHome();
            return;
        }

        // Set enter animation for login activity
        //overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        initializeViews();
        //setupAnimations();
        setupClickListeners();
    }

    private void initializeViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgetPassword = findViewById(R.id.tvForgotPassword);
    }

   /* private void setupAnimations() {
        // Staggered animations for login form
        new android.os.Handler().postDelayed(() -> {
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            tvLoginTitle.startAnimation(slideUp);
            tvLoginTitle.setVisibility(android.view.View.VISIBLE);
        }, 200);

        new android.os.Handler().postDelayed(() -> {
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            etEmail.startAnimation(slideUp);
            etEmail.setVisibility(android.view.View.VISIBLE);
        }, 400);

        new android.os.Handler().postDelayed(() -> {
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            etPassword.startAnimation(slideUp);
            etPassword.setVisibility(android.view.View.VISIBLE);
        }, 600);

        new android.os.Handler().postDelayed(() -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            btnLogin.startAnimation(bounce);
            btnLogin.setVisibility(android.view.View.VISIBLE);
        }, 800);
    }*/

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(login.this, RegisterActivity.class);
            startActivity(intent);
            //overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });

        tvForgetPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }


    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Please enter your email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Please enter your password");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            return;
        }

        // Show loading
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // Firebase Authentication
        authService.loginWithEmail(email, password, new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");


                    Animation scaleAnim = AnimationUtils.loadAnimation(login.this, R.anim.zoom_in);
                    btnLogin.startAnimation(scaleAnim);

                    Toast.makeText(login.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                    redirectToHome();
                   /*new android.os.Handler().postDelayed(() -> {
                        Intent intent = new Intent(login.this, HomeActivity.class);
                        intent.putExtra("email", email);
                        startActivity(intent);
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        finish();
                    }, 500);*/
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");

                    // Handle specific error messages
                    if (errorMessage.contains("invalid credential") ||
                            errorMessage.contains("wrong password")) {
                        // Animation shake = AnimationUtils.loadAnimation(login.this, R.anim.shake);
                        // btnLogin.startAnimation(shake);
                        Toast.makeText(login.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    } else if (errorMessage.contains("user not found")) {
                        Toast.makeText(login.this, "No account found with this email", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(login.this, "Login failed: " + errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }


    private void showForgotPasswordDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Reset Password");

        final EditText input = new EditText(this);
        input.setHint("Enter your email");
        builder.setView(input);

        builder.setPositiveButton("Send", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (!TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                sendPasswordResetEmail(email);
            } else {
                Toast.makeText(login.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void sendPasswordResetEmail(String email) {
        authService.sendPasswordResetEmail(email, new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                runOnUiThread(() ->
                        Toast.makeText(login.this, "Password reset email sent!", Toast.LENGTH_LONG).show()
                );
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() ->
                        Toast.makeText(login.this, "Failed to send reset email: " + errorMessage, Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void redirectToHome() {
        Intent intent = new Intent(login.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }



}