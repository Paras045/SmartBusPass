package com.smartbuspass.app.passes;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.Timestamp;
import com.smartbuspass.app.R;
import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.utils.Constants;
import com.smartbuspass.app.utils.FirebaseHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Buy a new bus pass — route selector shows all stops + distance info.
 */
public class BuyPassActivity extends AppCompatActivity {

    private AutoCompleteTextView  etRoute, etPassType;
    private TextInputEditText     etStartDate, etPassengerName;
    private TextInputLayout       tilRoute, tilPassType, tilStartDate, tilPassengerName;
    private MaterialButton        btnProceed;
    private CardView              cardSummary, cardRouteInfo;
    private TextView              tvTotalAmount, tvRouteDirection, tvRouteDistance, tvRouteOrigin;
    private LinearLayout          llStops;

    private FirebaseHelper firebaseHelper;
    private Calendar       selectedDate  = Calendar.getInstance();
    private String         selectedRoute;
    private String         selectedPassType;
    private int            selectedRouteIndex = -1;

    private final SimpleDateFormat sdf =
            new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_pass);
        firebaseHelper = new FirebaseHelper();
        initViews();
    }

    private void initViews() {
        tilRoute         = findViewById(R.id.til_route);
        tilPassType      = findViewById(R.id.til_pass_type);
        tilStartDate     = findViewById(R.id.til_start_date);
        tilPassengerName = findViewById(R.id.til_passenger_name);

        etRoute          = findViewById(R.id.et_route);
        etPassType       = findViewById(R.id.et_pass_type);
        etStartDate      = findViewById(R.id.et_start_date);
        etPassengerName  = findViewById(R.id.et_passenger_name);

        btnProceed       = findViewById(R.id.btn_proceed);
        cardSummary      = findViewById(R.id.card_summary);
        tvTotalAmount    = findViewById(R.id.tv_total_amount);

        // Route info card views
        cardRouteInfo    = findViewById(R.id.card_route_info);
        tvRouteDirection = findViewById(R.id.tv_route_direction);
        tvRouteDistance  = findViewById(R.id.tv_route_distance);
        tvRouteOrigin    = findViewById(R.id.tv_route_origin);
        llStops          = findViewById(R.id.ll_stops);

        // Back
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Route dropdown
        ArrayAdapter<String> routeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Constants.SAMPLE_ROUTES);
        etRoute.setAdapter(routeAdapter);
        etRoute.setOnItemClickListener((parent, view, pos, id) -> {
            selectedRoute      = Constants.SAMPLE_ROUTES[pos];
            selectedRouteIndex = pos;
            showRouteInfo(pos);
            updateSummary();
        });

        // Pass type dropdown
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Constants.PASS_TYPES);
        etPassType.setAdapter(typeAdapter);
        etPassType.setOnItemClickListener((parent, view, pos, id) -> {
            selectedPassType = Constants.PASS_TYPES[pos];
            updateSummary();
        });

        // Date picker
        etStartDate.setOnClickListener(v -> showDatePicker());
        if (tilStartDate.getEndIconDrawable() != null)
            tilStartDate.setEndIconOnClickListener(v -> showDatePicker());

        btnProceed.setOnClickListener(v -> attemptPurchase());
    }

    // ── Route info card ─────────────────────────────────────────────────────

    private void showRouteInfo(int index) {
        // Fill direction + distance
        tvRouteDirection.setText(Constants.ROUTE_DIRECTIONS[index]);
        tvRouteDistance.setText("📍 " + Constants.ROUTE_DISTANCES[index]);
        tvRouteOrigin.setText(Constants.ROUTE_ORIGINS[index]);

        // Build stop list dynamically
        llStops.removeAllViews();
        String[] stops = Constants.ROUTE_STOPS[index];
        for (int i = 0; i < stops.length; i++) {
            TextView tv = new TextView(this);
            boolean isFirst = i == 0;
            boolean isLast  = i == stops.length - 1;

            String prefix = isFirst ? "🟢 " : isLast ? "🏁 " : (i + 1) + ". ";
            tv.setText(prefix + stops[i]);
            tv.setTextSize(12.5f);
            tv.setTextColor(isLast
                    ? getColor(R.color.primary)
                    : getColor(R.color.text_primary));
            if (isFirst || isLast) tv.setTypeface(null, android.graphics.Typeface.BOLD);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 6);
            tv.setLayoutParams(lp);
            llStops.addView(tv);
        }

        cardRouteInfo.setVisibility(View.VISIBLE);
    }

    // ── Date picker ──────────────────────────────────────────────────────────

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate.set(year, month, day);
            etStartDate.setText(sdf.format(selectedDate.getTime()));
            updateSummary();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    // ── Summary card ─────────────────────────────────────────────────────────

    private void updateSummary() {
        if (selectedPassType == null) return;
        cardSummary.setVisibility(View.VISIBLE);
        tvTotalAmount.setText("Total:  ₹" + (int) getPriceForType(selectedPassType)
                + "  (" + selectedPassType + " Student Pass)");
    }

    private double getPriceForType(String type) {
        switch (type) {
            case BusPass.TYPE_WEEKLY: return Constants.PRICE_WEEKLY;
            case BusPass.TYPE_DAILY:  return Constants.PRICE_DAILY;
            default:                  return Constants.PRICE_MONTHLY;
        }
    }

    // ── Step 1: Validate ────────────────────────────────────────────────────

    private void attemptPurchase() {
        String name = etPassengerName.getText() != null
                      ? etPassengerName.getText().toString().trim() : "";

        tilRoute.setError(null);
        tilPassType.setError(null);
        tilStartDate.setError(null);
        tilPassengerName.setError(null);

        if (selectedRoute == null) {
            tilRoute.setError(getString(R.string.error_select_route)); return;
        }
        if (selectedPassType == null) {
            tilPassType.setError(getString(R.string.error_select_type)); return;
        }
        if (etStartDate.getText() == null || etStartDate.getText().toString().isEmpty()) {
            tilStartDate.setError(getString(R.string.error_select_date)); return;
        }
        if (TextUtils.isEmpty(name)) {
            tilPassengerName.setError(getString(R.string.error_empty_name)); return;
        }

        String uid = firebaseHelper.getCurrentUserId();
        if (uid == null) {
            Snackbar.make(btnProceed, getString(R.string.error_auth_failed),
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Build end date
        Calendar endDate = (Calendar) selectedDate.clone();
        switch (selectedPassType) {
            case BusPass.TYPE_WEEKLY: endDate.add(Calendar.WEEK_OF_YEAR, 1); break;
            case BusPass.TYPE_DAILY:  endDate.add(Calendar.DAY_OF_YEAR, 1);  break;
            default:                  endDate.add(Calendar.MONTH, 1);         break;
        }

        // Route ID based on index
        String routeId = selectedRouteIndex >= 0
                ? "route_00" + (selectedRouteIndex + 1) : "route_001";

        BusPass pass = new BusPass(uid, name, routeId, selectedRoute,
                selectedPassType,
                new Timestamp(selectedDate.getTime()),
                new Timestamp(endDate.getTime()),
                getPriceForType(selectedPassType));
        pass.setStatus(BusPass.STATUS_ACTIVE);

        showPaymentMethodDialog(pass);
    }

    // ── Step 2: Payment method ──────────────────────────────────────────────

    private void showPaymentMethodDialog(BusPass pass) {
        final String[] methods = {
            "📱  UPI  (GPay · PhonePe · Paytm)",
            "💳  Credit / Debit Card",
            "🏦  Net Banking",
            "💰  Cash at College Counter"
        };
        final int[] selected = {0};
        double amount = getPriceForType(pass.getPassType());

        new MaterialAlertDialogBuilder(this)
            .setTitle("Select Payment Method")
            .setSingleChoiceItems(methods, 0, (dialog, which) -> selected[0] = which)
            .setPositiveButton("Pay  ₹" + (int) amount,
                (dialog, which) -> processPayment(pass,
                    methods[selected[0]].replaceAll("[^a-zA-Z /]", "").trim()))
            .setNegativeButton("Cancel", null)
            .show();
    }

    // ── Step 3: Process & save ──────────────────────────────────────────────

    private void processPayment(BusPass pass, String methodLabel) {
        btnProceed.setEnabled(false);
        btnProceed.setText("Processing…");

        new Handler(Looper.getMainLooper()).postDelayed(() ->
            firebaseHelper.addPass(pass, new FirebaseHelper.OnCompleteListener() {
                @Override public void onSuccess() { showPaymentSuccess(pass, methodLabel); }
                @Override public void onFailure(Exception e) {
                    btnProceed.setEnabled(true);
                    btnProceed.setText(R.string.proceed_to_payment);
                    Snackbar.make(btnProceed, "Payment failed. Try again.",
                            Snackbar.LENGTH_LONG).show();
                }
            }), 2000);
    }

    // ── Step 4: Success ─────────────────────────────────────────────────────

    private void showPaymentSuccess(BusPass pass, String method) {
        // Build stops summary for the receipt
        String stopsSummary = "";
        if (selectedRouteIndex >= 0) {
            String[] stops = Constants.ROUTE_STOPS[selectedRouteIndex];
            stopsSummary = "\n\n🚏 Route: " + stops[0] + " → " + stops[stops.length - 1]
                    + "\n📍 " + Constants.ROUTE_DISTANCES[selectedRouteIndex];
        }

        new MaterialAlertDialogBuilder(this)
            .setTitle("✅  Payment Successful!")
            .setMessage(
                "🎫 Pass activated successfully!\n\n" +
                "Student: " + pass.getHolderName() + "\n" +
                "Type:    " + pass.getPassType() + " Pass\n" +
                "Amount:  ₹" + (int) pass.getAmount() + "\n" +
                "Via:     " + method +
                stopsSummary)
            .setPositiveButton("View My Passes", (dialog, which) -> finish())
            .setCancelable(false)
            .show();
    }
}
