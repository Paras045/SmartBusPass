package com.smartbuspass.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbuspass.app.R;
import com.smartbuspass.app.model.NotificationItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for displaying NotificationItem rows.
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotifViewHolder> {

    private final Context              context;
    private final List<NotificationItem> items;

    public NotificationAdapter(Context context) {
        this.context = context;
        this.items   = new ArrayList<>();
    }

    public void submitList(List<NotificationItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotifViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                                  .inflate(R.layout.item_notification, parent, false);
        return new NotifViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotifViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    // ── ViewHolder ─────────────────────────────────────────────────────────

    class NotifViewHolder extends RecyclerView.ViewHolder {

        private final ImageView iv_notif_icon;
        private final TextView  tv_notif_title;
        private final TextView  tv_notif_message;
        private final TextView  tv_notif_time;

        NotifViewHolder(@NonNull View itemView) {
            super(itemView);
            iv_notif_icon    = itemView.findViewById(R.id.iv_notif_icon);
            tv_notif_title   = itemView.findViewById(R.id.tv_notif_title);
            tv_notif_message = itemView.findViewById(R.id.tv_notif_message);
            tv_notif_time    = itemView.findViewById(R.id.tv_notif_time);
        }

        void bind(NotificationItem item) {
            tv_notif_title.setText(item.getTitle());
            tv_notif_message.setText(item.getMessage());
            tv_notif_time.setText(formatTime(item.getTimestamp()));

            // Choose icon by notification type
            if (NotificationItem.TYPE_EXPIRY.equals(item.getType())) {
                iv_notif_icon.setImageResource(R.drawable.ic_calendar);
            } else if (NotificationItem.TYPE_PURCHASE.equals(item.getType())) {
                iv_notif_icon.setImageResource(R.drawable.ic_check_circle);
            } else {
                iv_notif_icon.setImageResource(R.drawable.ic_notifications);
            }

            // Dim read notifications
            itemView.setAlpha(item.isRead() ? 0.6f : 1.0f);
        }

        private String formatTime(long millis) {
            long diff = System.currentTimeMillis() - millis;
            long minutes = diff / 60000;
            if (minutes < 60)   return minutes + "m ago";
            long hours = minutes / 60;
            if (hours < 24)     return hours + "h ago";
            long days = hours / 24;
            return days + "d ago";
        }
    }
}
