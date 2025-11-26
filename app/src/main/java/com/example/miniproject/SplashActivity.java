package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private static final int SPLASH_TIMEOUT = 2000; // Increased for animations

    private ImageView logoImage;
    private TextView  tvTagline;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);



        initializeViews();
        startAnimations();
    }

    private void initializeViews() {
        logoImage = findViewById(R.id.logoImage);

        tvTagline = findViewById(R.id.tvTagline);
        progressBar = findViewById(R.id.progressBar);
    }

    private void startAnimations() {
        // Logo bounce animation
        Animation bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce);
        logoImage.startAnimation(bounceAnim);


        // Tagline fade in animation
        new Handler().postDelayed(() -> {
            Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
            tvTagline.startAnimation(fadeIn);
            tvTagline.setAlpha(1.0f);
        }, 800);

        // Progress bar fade in
        new Handler().postDelayed(() -> {
            Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
            progressBar.startAnimation(fadeIn);
            progressBar.setAlpha(1.0f);
        }, 800);

        // Navigate to login after all animations
        new Handler().postDelayed(() -> {
            navigateToLogin();
        }, SPLASH_TIMEOUT);
    }

    private void navigateToLogin() {
        // Fade out current activity
        Animation fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out);
        findViewById(android.R.id.content).startAnimation(fadeOut);

        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                Intent intent = new Intent(SplashActivity.this, login.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Clear animations to prevent memory leaks

        logoImage.clearAnimation();
        tvTagline.clearAnimation();
        progressBar.clearAnimation();
    }
}