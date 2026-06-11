package com.smartbuspass.app.notifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbuspass.app.R;
import com.smartbuspass.app.adapter.NotificationAdapter;
import com.smartbuspass.app.model.NotificationItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays in-app notifications stored locally (and optionally synced from Firestore).
 */
public class NotificationsFragment extends Fragment {

    private NotificationAdapter adapter;
    private View                layoutEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notifications, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvNotifications = view.findViewById(R.id.rv_notifications);
        layoutEmpty = view.findViewById(R.id.layout_empty);

        adapter = new NotificationAdapter(requireContext());
        rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvNotifications.setAdapter(adapter);

        view.findViewById(R.id.tv_mark_all_read).setOnClickListener(v -> markAllRead());

        loadSampleNotifications();
    }

    private void loadSampleNotifications() {
        List<NotificationItem> samples = new ArrayList<>();
        long now = System.currentTimeMillis();

        samples.add(new NotificationItem("1", "Pass Expiry Reminder",
            "Your monthly pass expires in 3 days!",
            NotificationItem.TYPE_EXPIRY, now - 3600000L));

        samples.add(new NotificationItem("2", "Pass Purchased",
            "Route 42 Monthly Pass activated successfully.",
            NotificationItem.TYPE_PURCHASE, now - 86400000L));

        samples.add(new NotificationItem("3", "Service Update",
            "Route 7 will be delayed tomorrow due to maintenance.",
            NotificationItem.TYPE_GENERAL, now - 172800000L));

        showNotifications(samples);
    }

    private void showNotifications(List<NotificationItem> items) {
        if (items == null || items.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            adapter.submitList(items);
        }
    }

    private void markAllRead() {
        // Mark all items as read — in a real app, update Firestore / local DB
        android.widget.Toast.makeText(requireContext(), "All marked as read", android.widget.Toast.LENGTH_SHORT).show();
    }
}
