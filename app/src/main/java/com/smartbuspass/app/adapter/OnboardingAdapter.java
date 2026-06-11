package com.smartbuspass.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbuspass.app.R;

import java.util.List;

/**
 * ViewPager2 adapter for onboarding pages.
 * Each page has an image resource, title, and description.
 */
public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    public static class OnboardingPage {
        public final int    imageRes;
        public final String title;
        public final String description;

        public OnboardingPage(int imageRes, String title, String description) {
            this.imageRes    = imageRes;
            this.title       = title;
            this.description = description;
        }
    }

    private final List<OnboardingPage> pages;

    public OnboardingAdapter(List<OnboardingPage> pages) {
        this.pages = pages;
    }

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                                  .inflate(R.layout.item_onboarding_page, parent, false);
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        OnboardingPage page = pages.get(position);
        holder.iv_onboarding.setImageResource(page.imageRes);
        holder.tv_title.setText(page.title);
        holder.tv_description.setText(page.description);
    }

    @Override
    public int getItemCount() { return pages.size(); }

    // ── ViewHolder ─────────────────────────────────────────────────────────

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {
        final ImageView iv_onboarding;
        final TextView  tv_title;
        final TextView  tv_description;

        OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            iv_onboarding  = itemView.findViewById(R.id.iv_onboarding);
            tv_title       = itemView.findViewById(R.id.tv_title);
            tv_description = itemView.findViewById(R.id.tv_description);
        }
    }
}
