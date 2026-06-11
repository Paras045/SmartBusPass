package com.smartbuspass.app.conductor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.FirebaseFirestore;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;
import com.smartbuspass.app.R;
import com.smartbuspass.app.auth.LoginActivity;
import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.utils.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Conductor dashboard — shows session stats and lets the conductor
 * scan student QR codes to verify bus pass validity in real time.
 *
 * QR format (from QRGenerator): "SBP|passId|userId|routeId|validToMillis"
 */
public class ConductorDashboardActivity extends AppCompatActivity {

    private TextView tvConductorName, tvTotalScanned, tvValidCount, tvInvalidCount;
    private RecyclerView rvRecentScans;

    private int totalScanned = 0;
    private int validCount   = 0;
    private int invalidCount = 0;

    private final List<ScanRecord> recentScans = new ArrayList<>();
    private ScanRecordAdapter adapter;
    private final SimpleDateFormat timeFmt =
        new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

    // ── ZXing launcher (modern ActivityResult API) ─────────────────────────
    private final androidx.activity.result.ActivityResultLauncher<ScanOptions> scanLauncher =
        registerForActivityResult(new ScanContract(), this::onScanResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conductor_dashboard);

        tvConductorName = findViewById(R.id.tv_conductor_name);
        tvTotalScanned  = findViewById(R.id.tv_total_scanned);
        tvValidCount    = findViewById(R.id.tv_valid_count);
        tvInvalidCount  = findViewById(R.id.tv_invalid_count);
        rvRecentScans   = findViewById(R.id.rv_recent_scans);

        // Set conductor name from intent
        String name = getIntent().getStringExtra("conductorName");
        tvConductorName.setText(name != null ? name : "Conductor");

        // Recent scans list
        adapter = new ScanRecordAdapter(recentScans);
        rvRecentScans.setLayoutManager(new LinearLayoutManager(this));
        rvRecentScans.setAdapter(adapter);

        // Scan button
        findViewById(R.id.btn_scan_qr).setOnClickListener(v -> launchScanner());

        // Logout
        findViewById(R.id.btn_conductor_logout).setOnClickListener(v ->
            new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("End your conductor session?")
                .setPositiveButton("Logout", (d, w) -> {
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
                    startActivity(new Intent(this, LoginActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show());
    }

    // ── Launch ZXing QR scanner ─────────────────────────────────────────────

    private void launchScanner() {
        ScanOptions options = new ScanOptions()
            .setPrompt("Scan student pass QR code")
            .setBeepEnabled(true)
            .setOrientationLocked(true)
            .setCaptureActivity(CustomScannerActivity.class)
            .setBarcodeImageEnabled(false)
            .setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        scanLauncher.launch(options);
    }

    // ── Handle scan result ──────────────────────────────────────────────────

    private void onScanResult(ScanIntentResult result) {
        if (result.getContents() == null) return; // user cancelled

        String raw = result.getContents().trim();

        // Validate format: "SBP|passId|userId|routeId|validToMillis"
        if (!raw.startsWith("SBP|")) {
            showResultDialog("❓ Unknown QR", "This QR code is not a SmartBusPass ticket.", false);
            recordScan("Unknown QR", "N/A", false);
            return;
        }

        String[] parts = raw.split("\\|");
        if (parts.length < 5) {
            showResultDialog("❌ Invalid QR", "QR data is corrupted or unreadable.", false);
            recordScan("Corrupted QR", "N/A", false);
            return;
        }

        String passId      = parts[1];
        String routeId     = parts[3];
        long   validToMs   = 0;
        try { validToMs = Long.parseLong(parts[4]); } catch (NumberFormatException ignored) {}

        // Quick expiry check from QR data itself (no network needed)
        if (validToMs > 0 && System.currentTimeMillis() > validToMs) {
            String expiredOn = timeFmt.format(new Date(validToMs));
            showResultDialog("⚠️ Pass EXPIRED",
                "This pass expired on: " + new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(new Date(validToMs)), false);
            recordScan(passId, routeId, false);
            return;
        }

        // Full Firestore verification for status
        verifyPassInFirestore(passId, routeId);
    }

    // ── Firestore verification ──────────────────────────────────────────────

    private void verifyPassInFirestore(String passId, String routeIdFromQR) {
        // Show loading dialog
        AlertDialog loading = new MaterialAlertDialogBuilder(this)
            .setMessage("🔍 Verifying pass…")
            .setCancelable(false)
            .show();

        FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_PASSES)
            .document(passId)
            .get()
            .addOnSuccessListener(doc -> {
                loading.dismiss();
                if (!doc.exists()) {
                    showResultDialog("❌ Pass NOT Found",
                        "No record of this pass in the system. May be fake!", false);
                    recordScan(passId, routeIdFromQR, false);
                    return;
                }

                BusPass pass = doc.toObject(BusPass.class);
                if (pass == null) {
                    showResultDialog("❌ Error", "Could not read pass data.", false);
                    recordScan(passId, routeIdFromQR, false);
                    return;
                }

                boolean isActive = BusPass.STATUS_ACTIVE.equals(pass.getStatus());
                boolean notExpired = pass.getValidTo() != null &&
                    pass.getValidTo().toDate().getTime() > System.currentTimeMillis();

                if (isActive && notExpired) {
                    String expiry = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        .format(pass.getValidTo().toDate());
                    showResultDialog("✅ VALID PASS",
                        "👤 Student: " + pass.getHolderName() +
                        "\n🚌 Route: "   + pass.getRouteName()  +
                        "\n🎫 Type: "    + pass.getPassType()   +
                        "\n📅 Valid to: " + expiry, true);
                    recordScan(pass.getHolderName(), pass.getRouteName(), true);
                } else if (!notExpired) {
                    showResultDialog("⚠️ EXPIRED PASS",
                        "Student: " + pass.getHolderName() + "\nThis pass has expired!", false);
                    recordScan(pass.getHolderName(), pass.getRouteName(), false);
                } else {
                    showResultDialog("❌ INACTIVE PASS",
                        "Student: " + pass.getHolderName() + "\nPass status: " + pass.getStatus(), false);
                    recordScan(pass.getHolderName(), pass.getRouteName(), false);
                }
            })
            .addOnFailureListener(e -> {
                loading.dismiss();
                showResultDialog("⚠️ Verification Error",
                    "Could not verify pass. Error: " + e.getLocalizedMessage(), false);
            });
    }

    // ── Result dialog ───────────────────────────────────────────────────────

    private void showResultDialog(String title, String message, boolean valid) {
        int color = valid ? 0xFF2E7D32 : 0xFFB71C1C; // green or red
        new MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Next Scan", (d, w) -> launchScanner())
            .setNegativeButton("Done", null)
            .show();
        updateStats(valid);
    }

    // ── Session stats ───────────────────────────────────────────────────────

    private void updateStats(boolean valid) {
        totalScanned++;
        if (valid) validCount++; else invalidCount++;
        tvTotalScanned.setText(String.valueOf(totalScanned));
        tvValidCount.setText(String.valueOf(validCount));
        tvInvalidCount.setText(String.valueOf(invalidCount));
    }

    private void recordScan(String name, String route, boolean valid) {
        recentScans.add(0, new ScanRecord(name, route, valid, timeFmt.format(new Date())));
        if (recentScans.size() > 20) recentScans.remove(recentScans.size() - 1);
        adapter.notifyDataSetChanged();
    }

    // ── ScanRecord model ────────────────────────────────────────────────────

    static class ScanRecord {
        final String  name, route, time;
        final boolean valid;
        ScanRecord(String name, String route, boolean valid, String time) {
            this.name  = name;
            this.route = route;
            this.valid = valid;
            this.time  = time;
        }
    }

    // ── Recent scans RecyclerView adapter ──────────────────────────────────

    static class ScanRecordAdapter extends RecyclerView.Adapter<ScanRecordAdapter.VH> {
        private final List<ScanRecord> data;
        ScanRecordAdapter(List<ScanRecord> data) { this.data = data; }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.two_line_list_item, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            ScanRecord r = data.get(pos);
            h.line1.setText((r.valid ? "✅ " : "❌ ") + r.name + "  —  " + r.route);
            h.line2.setText(r.time);
            h.line1.setTextColor(r.valid ? 0xFF2E7D32 : 0xFFB71C1C);
        }

        @Override public int getItemCount() { return data.size(); }

        static class VH extends RecyclerView.ViewHolder {
            final TextView line1, line2;
            VH(View v) {
                super(v);
                line1 = v.findViewById(android.R.id.text1);
                line2 = v.findViewById(android.R.id.text2);
            }
        }
    }
}
