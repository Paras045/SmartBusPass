package com.smartbuspass.app.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbuspass.app.R;
import com.smartbuspass.app.adapter.PassCardAdapter;
import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.model.User;
import com.smartbuspass.app.passes.BuyPassActivity;
import com.smartbuspass.app.passes.QRPassActivity;
import com.smartbuspass.app.utils.Constants;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Home dashboard fragment: greeting, active pass card, quick actions, recent activity.
 */
public class HomeFragment extends Fragment {

    private HomeViewModel     viewModel;
    private PassCardAdapter   recentAdapter;

    private TextView tvGreeting, tvUserName, tvPassRoute, tvPassType, tvExpiry, tvDaysRemaining, tvNoActivity;
    private View     cardActivePass;
    private RecyclerView rvRecent;

    private final SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel      = new ViewModelProvider(this).get(HomeViewModel.class);
        tvGreeting     = view.findViewById(R.id.tv_greeting);
        tvUserName     = view.findViewById(R.id.tv_user_name);
        tvPassRoute    = view.findViewById(R.id.tv_pass_route);
        tvPassType     = view.findViewById(R.id.tv_pass_type);
        tvExpiry       = view.findViewById(R.id.tv_expiry);
        tvDaysRemaining = view.findViewById(R.id.tv_days_remaining);
        tvNoActivity   = view.findViewById(R.id.tv_no_activity);
        cardActivePass = view.findViewById(R.id.card_active_pass);
        rvRecent       = view.findViewById(R.id.rv_recent_activity);

        // Greeting by time of day
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12)      tvGreeting.setText(R.string.greeting_morning);
        else if (hour < 17) tvGreeting.setText(R.string.greeting_afternoon);
        else                tvGreeting.setText(R.string.greeting_evening);

        // Recent activity RecyclerView
        recentAdapter = new PassCardAdapter(requireContext());
        rvRecent.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRecent.setAdapter(recentAdapter);
        rvRecent.setNestedScrollingEnabled(false);

        // Quick action wiring
        view.findViewById(R.id.action_buy).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), BuyPassActivity.class)));

        view.findViewById(R.id.action_renew).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), BuyPassActivity.class)));

        view.findViewById(R.id.action_qr).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), QRPassActivity.class)));

        view.findViewById(R.id.action_routes).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), com.smartbuspass.app.home.RoutesActivity.class)));

        view.findViewById(R.id.iv_qr_shortcut).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), QRPassActivity.class)));

        view.findViewById(R.id.tv_view_all).setOnClickListener(v ->
            androidx.navigation.Navigation.findNavController(v)
                .navigate(R.id.passesFragment));

        // Observe user profile
        viewModel.getUser().observe(getViewLifecycleOwner(), this::bindUser);

        // Observe passes
        viewModel.getPasses().observe(getViewLifecycleOwner(), this::bindPasses);
    }

    private void bindUser(User user) {
        if (user == null) return;
        tvUserName.setText(user.getFullName() != null ? user.getFullName() : "Commuter");
    }

    private void bindPasses(List<BusPass> passes) {
        if (passes == null || passes.isEmpty()) {
            cardActivePass.setVisibility(View.GONE);
            tvNoActivity.setVisibility(View.VISIBLE);
            return;
        }

        // Find first active pass
        BusPass active = null;
        for (BusPass p : passes) {
            if (p.isActive()) { active = p; break; }
        }

        if (active != null) {
            cardActivePass.setVisibility(View.VISIBLE);
            tvPassRoute.setText(active.getRouteName());
            tvPassType.setText(active.getPassType());
            if (active.getValidTo() != null) {
                tvExpiry.setText(getString(R.string.expires_on, sdf.format(active.getValidTo().toDate())));
                long diffMs   = active.getValidTo().toDate().getTime() - System.currentTimeMillis();
                int  diffDays = (int) (diffMs / (1000 * 60 * 60 * 24));
                tvDaysRemaining.setText(getString(R.string.days_remaining, diffDays));
            }
        }

        // Show recent passes (up to 3)
        List<BusPass> recent = passes.subList(0, Math.min(3, passes.size()));
        recentAdapter.submitList(recent);
        tvNoActivity.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
