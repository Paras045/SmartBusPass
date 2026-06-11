package com.smartbuspass.app.passes;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartbuspass.app.R;
import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.utils.Constants;
import com.smartbuspass.app.utils.FirebaseHelper;
import com.smartbuspass.app.utils.QRGenerator;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Displays the QR code for a specific BusPass.
 * Generates QR in a background thread to avoid blocking the UI.
 */
public class QRPassActivity extends AppCompatActivity {

    private ImageView  ivQrCode;
    private ProgressBar progressQr;
    private TextView   tvQrRoute, tvQrHolder, tvQrExpiry, tvQrPassId;
    private Bitmap     currentQrBitmap;

    private FirebaseHelper   firebaseHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_pass);

        firebaseHelper = new FirebaseHelper();
        initViews();

        String passId = getIntent().getStringExtra(Constants.EXTRA_PASS_ID);
        if (passId != null && !passId.isEmpty()) {
            loadPassAndGenerateQR(passId);
        } else {
            // Launched without a pass ID (e.g., from Home quick action) — show most recent active
            loadMostRecentActivePass();
        }
    }

    private void initViews() {
        ivQrCode    = findViewById(R.id.iv_qr_code);
        progressQr  = findViewById(R.id.progress_qr);
        tvQrRoute   = findViewById(R.id.tv_qr_route);
        tvQrHolder  = findViewById(R.id.tv_qr_holder);
        tvQrExpiry  = findViewById(R.id.tv_qr_expiry);
        tvQrPassId  = findViewById(R.id.tv_qr_pass_id);

        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Share and Download buttons
        findViewById(R.id.btn_share_qr).setOnClickListener(v -> shareQR());

        findViewById(R.id.btn_download_qr).setOnClickListener(v -> downloadQR());
    }

    private void loadPassAndGenerateQR(String passId) {
        showQrLoading(true);
        FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_PASSES)
            .document(passId)
            .get()
            .addOnSuccessListener(snapshot -> {
                BusPass pass = snapshot.toObject(BusPass.class);
                if (pass != null) bindPass(pass);
                showQrLoading(false);
            })
            .addOnFailureListener(e -> showQrLoading(false));
    }

    private void loadMostRecentActivePass() {
        String uid = firebaseHelper.getCurrentUserId();
        if (uid == null) return;
        showQrLoading(true);

        FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_PASSES)
            .whereEqualTo("userId", uid)
            .whereEqualTo("status", BusPass.STATUS_ACTIVE)
            .limit(1)
            .get()
            .addOnSuccessListener(snapshots -> {
                showQrLoading(false);
                if (!snapshots.isEmpty()) {
                    BusPass pass = snapshots.getDocuments().get(0).toObject(BusPass.class);
                    if (pass != null) bindPass(pass);
                }
            })
            .addOnFailureListener(e -> showQrLoading(false));
    }

    private void bindPass(BusPass pass) {
        tvQrRoute.setText(pass.getRouteName());
        tvQrHolder.setText(pass.getHolderName());
        tvQrPassId.setText("#SBP-" + (pass.getPassId() != null
            ? pass.getPassId().substring(0, Math.min(5, pass.getPassId().length())).toUpperCase()
            : "00000"));

        if (pass.getValidTo() != null) {
            tvQrExpiry.setText(sdf.format(pass.getValidTo().toDate()));
        }

        // Generate QR in background
        String qrContent = QRGenerator.buildQRContent(
            pass.getPassId() != null ? pass.getPassId() : "unknown",
            pass.getUserId()  != null ? pass.getUserId()  : "unknown",
            pass.getRouteId() != null ? pass.getRouteId() : "unknown",
            pass.getValidTo() != null ? pass.getValidTo().toDate().getTime() : 0
        );

        showQrLoading(true);
        executor.execute(() -> {
            Bitmap qrBitmap = QRGenerator.generateQR(qrContent, 512);
            runOnUiThread(() -> {
                showQrLoading(false);
                if (qrBitmap != null) {
                    ivQrCode.setImageBitmap(qrBitmap);
                    currentQrBitmap = qrBitmap;
                }
            });
        });
    }

    private void shareQR() {
        if (currentQrBitmap == null) {
            android.widget.Toast.makeText(this, "QR Code is not ready yet", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            java.io.File cachePath = new java.io.File(getCacheDir(), "images");
            if (!cachePath.exists()) cachePath.mkdirs();
            java.io.File file = new java.io.File(cachePath, "smartbuspass_qr.png");
            java.io.FileOutputStream stream = new java.io.FileOutputStream(file);
            currentQrBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();

            android.net.Uri contentUri = androidx.core.content.FileProvider.getUriForFile(
                this, "com.smartbuspass.app.fileprovider", file);

            if (contentUri != null) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.setDataAndType(contentUri, getContentResolver().getType(contentUri));
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Here is my SmartBusPass QR Code for " + tvQrRoute.getText().toString());
                shareIntent.setType("image/png");
                startActivity(Intent.createChooser(shareIntent, "Share QR Code"));
            }
        } catch (java.io.IOException e) {
            android.widget.Toast.makeText(this, "Error sharing QR Code", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void downloadQR() {
        if (currentQrBitmap == null) {
            android.widget.Toast.makeText(this, "QR Code is not ready yet", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        String filename = "SmartBusPass_" + System.currentTimeMillis() + ".png";
        java.io.OutputStream fos = null;

        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                android.content.ContentResolver resolver = getContentResolver();
                android.content.ContentValues contentValues = new android.content.ContentValues();
                contentValues.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, filename);
                contentValues.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");
                contentValues.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/SmartBusPass");

                android.net.Uri imageUri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                if (imageUri != null) {
                    fos = resolver.openOutputStream(imageUri);
                }
            } else {
                java.io.File imagesDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES);
                java.io.File sbpDir = new java.io.File(imagesDir, "SmartBusPass");
                if (!sbpDir.exists()) sbpDir.mkdirs();
                java.io.File image = new java.io.File(sbpDir, filename);
                fos = new java.io.FileOutputStream(image);
            }

            if (fos != null) {
                currentQrBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.close();
                android.widget.Toast.makeText(this, "QR Code saved to Gallery", android.widget.Toast.LENGTH_LONG).show();
            } else {
                android.widget.Toast.makeText(this, "Failed to save QR Code", android.widget.Toast.LENGTH_SHORT).show();
            }
        } catch (java.io.IOException e) {
            android.widget.Toast.makeText(this, "Error saving QR Code", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void showQrLoading(boolean show) {
        progressQr.setVisibility(show ? View.VISIBLE : View.GONE);
        ivQrCode.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
