package com.smartbuspass.app.conductor;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageButton;

import com.journeyapps.barcodescanner.CaptureActivity;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.smartbuspass.app.R;

/**
 * Custom CaptureActivity for the QR code scanner.
 * Locks the orientation in portrait (handled via AndroidManifest) and styles
 * the layout with custom viewfinder shapes, glassmorphism buttons, and laser animation.
 */
public class CustomScannerActivity extends CaptureActivity {

    private DecoratedBarcodeView barcodeScannerView;
    private ImageButton btnFlashlight;
    private boolean isFlashOn = false;

    @Override
    protected DecoratedBarcodeView initializeContent() {
        setContentView(R.layout.activity_custom_scanner);
        
        barcodeScannerView = findViewById(R.id.zxing_barcode_scanner);
        
        // Hide default status text and default viewfinder from ZXing to use our custom design
        if (barcodeScannerView != null) {
            barcodeScannerView.setStatusText("");
            if (barcodeScannerView.getViewFinder() != null) {
                barcodeScannerView.getViewFinder().setVisibility(View.GONE);
            }
        }
        
        return barcodeScannerView;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        btnFlashlight = findViewById(R.id.btn_flashlight);
        ImageButton btnClose = findViewById(R.id.btn_close_scanner);
        View laser = findViewById(R.id.scanner_laser);

        // Flashlight toggle logic
        if (btnFlashlight != null && barcodeScannerView != null) {
            if (!hasFlash()) {
                btnFlashlight.setVisibility(View.GONE);
            } else {
                btnFlashlight.setOnClickListener(v -> toggleFlash());
                
                // Synch UI state with actual torch state
                barcodeScannerView.setTorchListener(new DecoratedBarcodeView.TorchListener() {
                    @Override
                    public void onTorchOn() {
                        isFlashOn = true;
                        btnFlashlight.setImageResource(R.drawable.ic_flash_on);
                    }

                    @Override
                    public void onTorchOff() {
                        isFlashOn = false;
                        btnFlashlight.setImageResource(R.drawable.ic_flash_off);
                    }
                });
            }
        }

        // Close scanner
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        // Sleek laser line animation sliding up and down
        if (laser != null) {
            TranslateAnimation animation = new TranslateAnimation(
                    Animation.RELATIVE_TO_SELF, 0.0f,
                    Animation.RELATIVE_TO_SELF, 0.0f,
                    Animation.RELATIVE_TO_PARENT, -0.45f,
                    Animation.RELATIVE_TO_PARENT, 0.45f
            );
            animation.setDuration(2200);
            animation.setRepeatCount(Animation.INFINITE);
            animation.setRepeatMode(Animation.REVERSE);
            laser.startAnimation(animation);
        }
    }

    private boolean hasFlash() {
        return getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_FLASH);
    }

    private void toggleFlash() {
        if (isFlashOn) {
            barcodeScannerView.setTorchOff();
        } else {
            barcodeScannerView.setTorchOn();
        }
    }
}
