package com.smartbuspass.app.passes;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.smartbuspass.app.R;
import com.smartbuspass.app.adapter.PassCardAdapter;

import java.util.List;

/**
 * Displays all the user's bus passes with SwipeToRefresh and a FAB to buy new ones.
 */
public class PassesFragment extends Fragment {

    private PassesViewModel  viewModel;
    private PassCardAdapter  adapter;

    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView       rvPasses;
    private View               layoutEmpty;
    private View               progressLoading;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_passes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel       = new ViewModelProvider(this).get(PassesViewModel.class);
        swipeRefresh    = view.findViewById(R.id.swipe_refresh);
        rvPasses        = view.findViewById(R.id.rv_passes);
        layoutEmpty     = view.findViewById(R.id.layout_empty);
        progressLoading = view.findViewById(R.id.progress_loading);

        // SwipeRefresh tint
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.secondary);

        // Adapter + RecyclerView
        adapter  = new PassCardAdapter(requireContext());
        rvPasses.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPasses.setAdapter(adapter);

        // FAB
        FloatingActionButton fab = view.findViewById(R.id.fab_add_pass);
        fab.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), BuyPassActivity.class)));

        // Empty state buy button
        view.findViewById(R.id.btn_buy_first_pass).setOnClickListener(v ->
            startActivity(new Intent(requireContext(), BuyPassActivity.class)));

        // SwipeRefresh reloads data (Firestore snapshot listener handles it automatically)
        swipeRefresh.setOnRefreshListener(() -> swipeRefresh.setRefreshing(false));

        // Observe passes
        showLoading(true);
        viewModel.getPasses().observe(getViewLifecycleOwner(), passes -> {
            showLoading(false);
            swipeRefresh.setRefreshing(false);
            if (passes == null || passes.isEmpty()) {
                layoutEmpty.setVisibility(View.VISIBLE);
                rvPasses.setVisibility(View.GONE);
            } else {
                layoutEmpty.setVisibility(View.GONE);
                rvPasses.setVisibility(View.VISIBLE);
                adapter.submitList(passes);
            }
        });
    }

    private void showLoading(boolean show) {
        progressLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        rvPasses.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
