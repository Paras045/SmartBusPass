package com.smartbuspass.app.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.smartbuspass.app.R;
import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.passes.QRPassActivity;
import com.smartbuspass.app.utils.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for displaying BusPass cards in the Passes fragment.
 */
public class PassCardAdapter extends RecyclerView.Adapter<PassCardAdapter.PassViewHolder> {

    private final Context       context;
    private final List<BusPass> passes;
    private final SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public PassCardAdapter(Context context) {
        this.context = context;
        this.passes  = new ArrayList<>();
    }

    public void submitList(List<BusPass> newList) {
        passes.clear();
        if (newList != null) passes.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                                  .inflate(R.layout.item_pass_card, parent, false);
        return new PassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PassViewHolder holder, int position) {
        BusPass pass = passes.get(position);
        holder.bind(pass);
    }

    @Override
    public int getItemCount() { return passes.size(); }

    // ── ViewHolder ─────────────────────────────────────────────────────────

    class PassViewHolder extends RecyclerView.ViewHolder {

        private final TextView tv_pass_type;
        private final TextView tv_pass_route;
        private final TextView tv_status;
        private final TextView tv_holder_name;
        private final TextView tv_expiry_date;
        private final MaterialButton btn_view_qr;

        PassViewHolder(@NonNull View itemView) {
            super(itemView);
            tv_pass_type   = itemView.findViewById(R.id.tv_pass_type);
            tv_pass_route  = itemView.findViewById(R.id.tv_pass_route);
            tv_status      = itemView.findViewById(R.id.tv_status);
            tv_holder_name = itemView.findViewById(R.id.tv_holder_name);
            tv_expiry_date = itemView.findViewById(R.id.tv_expiry_date);
            btn_view_qr    = itemView.findViewById(R.id.btn_view_qr);
        }

        void bind(BusPass pass) {
            tv_pass_type.setText(pass.getPassType());
            tv_pass_route.setText(pass.getRouteName());
            tv_holder_name.setText(pass.getHolderName());

            // Expiry date
            if (pass.getValidTo() != null) {
                tv_expiry_date.setText(sdf.format(pass.getValidTo().toDate()));
            }

            // Status badge
            tv_status.setText(capitalize(pass.getStatus()));
            switch (pass.getStatus()) {
                case BusPass.STATUS_ACTIVE:
                    tv_status.setBackgroundResource(R.drawable.bg_status_active);
                    tv_status.setTextColor(context.getColor(R.color.status_active));
                    break;
                case BusPass.STATUS_EXPIRED:
                    tv_status.setBackgroundResource(R.drawable.bg_status_expired);
                    tv_status.setTextColor(context.getColor(R.color.status_expired));
                    break;
                default:
                    tv_status.setBackgroundResource(R.drawable.bg_status_pending);
                    tv_status.setTextColor(context.getColor(R.color.status_pending));
                    break;
            }

            // QR button — only active passes can show QR
            btn_view_qr.setEnabled(BusPass.STATUS_ACTIVE.equals(pass.getStatus()));
            btn_view_qr.setOnClickListener(v -> {
                Intent intent = new Intent(context, QRPassActivity.class);
                intent.putExtra(Constants.EXTRA_PASS_ID, pass.getPassId());
                context.startActivity(intent);
            });
        }

        private String capitalize(String s) {
            if (s == null || s.isEmpty()) return s;
            return Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }
    }
}
