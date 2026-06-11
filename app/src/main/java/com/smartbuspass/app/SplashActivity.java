package com.smartbuspass.app;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.smartbuspass.app.auth.LoginActivity;
import com.smartbuspass.app.onboarding.OnboardingActivity;
import com.smartbuspass.app.utils.PreferenceManager;

/**
 * Splash screen with logo animation. Routes to Onboarding, Login, or Main.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION_MS = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivLogo    = findViewById(R.id.iv_logo);
        TextView  tvAppName = findViewById(R.id.tv_app_name);
        TextView  tvTagline = findViewById(R.id.tv_tagline);

        // Animate logo alpha + scale
        ObjectAnimator logoAlpha = ObjectAnimator.ofFloat(ivLogo, "alpha", 0f, 1f);
        ObjectAnimator logoScale = ObjectAnimator.ofFloat(ivLogo, "scaleX", 0.6f, 1f);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(ivLogo, "scaleY", 0.6f, 1f);

        // Animate text sequentially after logo
        ObjectAnimator nameAlpha   = ObjectAnimator.ofFloat(tvAppName, "alpha", 0f, 1f);
        ObjectAnimator nameTransY  = ObjectAnimator.ofFloat(tvAppName, "translationY", 40f, 0f);
        ObjectAnimator taglineAlpha = ObjectAnimator.ofFloat(tvTagline, "alpha", 0f, 1f);

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoAlpha, logoScale, logoScaleY);
        logoSet.setDuration(600);
        logoSet.setInterpolator(new DecelerateInterpolator());

        AnimatorSet nameSet = new AnimatorSet();
        nameSet.playTogether(nameAlpha, nameTransY);
        nameSet.setDuration(400);
        nameSet.setStartDelay(500);

        taglineAlpha.setDuration(400);
        taglineAlpha.setStartDelay(700);

        AnimatorSet fullSet = new AnimatorSet();
        fullSet.playTogether(logoSet, nameSet, taglineAlpha);
        fullSet.start();

        // Navigate after delay
        new Handler(Looper.getMainLooper()).postDelayed(this::navigate, SPLASH_DURATION_MS);
    }

    private void navigate() {
        PreferenceManager prefs = new PreferenceManager(this);
        Intent intent;

        if (!prefs.isOnboardingDone()) {
            intent = new Intent(this, OnboardingActivity.class);
        } else if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            intent = new Intent(this, LoginActivity.class);
        } else {
            intent = new Intent(this, MainActivity.class);
        }

        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }
}
