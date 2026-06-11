package com.smartbuspass.app.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.smartbuspass.app.R;
import com.smartbuspass.app.adapter.OnboardingAdapter;
import com.smartbuspass.app.adapter.OnboardingAdapter.OnboardingPage;
import com.smartbuspass.app.auth.LoginActivity;
import com.smartbuspass.app.utils.PreferenceManager;

import java.util.Arrays;
import java.util.List;

/**
 * Three-page onboarding flow using ViewPager2.
 */
public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2       viewPager;
    private LinearLayout     layoutDots;
    private MaterialButton   btnNext;
    private TextView         btnSkip;
    private PreferenceManager prefs;

    private static final int PAGE_COUNT = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        prefs      = new PreferenceManager(this);
        viewPager  = findViewById(R.id.viewpager_onboarding);
        layoutDots = findViewById(R.id.layout_dots);
        btnNext    = findViewById(R.id.btn_next);
        btnSkip    = findViewById(R.id.btn_skip);

        List<OnboardingPage> pages = Arrays.asList(
            new OnboardingPage(R.drawable.ic_bus,
                getString(R.string.onboarding_title_1),
                getString(R.string.onboarding_desc_1)),
            new OnboardingPage(R.drawable.ic_location,
                getString(R.string.onboarding_title_2),
                getString(R.string.onboarding_desc_2)),
            new OnboardingPage(R.drawable.ic_refresh,
                getString(R.string.onboarding_title_3),
                getString(R.string.onboarding_desc_3))
        );

        OnboardingAdapter adapter = new OnboardingAdapter(pages);
        viewPager.setAdapter(adapter);

        buildDots(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                buildDots(position);
                if (position == PAGE_COUNT - 1) {
                    btnNext.setText(getString(R.string.btn_get_started));
                } else {
                    btnNext.setText(getString(R.string.btn_next));
                }
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < PAGE_COUNT - 1) {
                viewPager.setCurrentItem(current + 1, true);
            } else {
                finishOnboarding();
            }
        });

        btnSkip.setOnClickListener(v -> finishOnboarding());
    }

    private void buildDots(int activeIndex) {
        layoutDots.removeAllViews();
        for (int i = 0; i < PAGE_COUNT; i++) {
            View dot = new View(this);
            int size  = i == activeIndex ? 28 : 16;
            int sizePx = (int) (getResources().getDisplayMetrics().density * (i == activeIndex ? 10 : 8));
            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(sizePx * (i == activeIndex ? 3 : 1), sizePx);
            params.setMargins(8, 0, 8, 0);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(i == activeIndex
                ? R.drawable.bg_button_primary
                : R.drawable.bg_button_outline);
            layoutDots.addView(dot);
        }
    }

    private void finishOnboarding() {
        prefs.setOnboardingDone(true);
        startActivity(new Intent(this, LoginActivity.class));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }
}
