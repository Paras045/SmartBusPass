package com.smartbuspass.app.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.smartbuspass.app.R;
import com.smartbuspass.app.utils.PreferenceManager;

/**
 * Settings fragment: dark mode toggle, notification prefs, about links.
 */
public class SettingsFragment extends Fragment {

    private PreferenceManager prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = new PreferenceManager(requireContext());

        SwitchMaterial switchDark        = view.findViewById(R.id.switch_dark_mode);
        SwitchMaterial switchNotif       = view.findViewById(R.id.switch_notifications);
        SwitchMaterial switchExpiry      = view.findViewById(R.id.switch_expiry_reminder);

        // Restore saved prefs
        switchDark.setChecked(prefs.isDarkMode());
        switchNotif.setChecked(prefs.isPushNotificationsEnabled());
        switchExpiry.setChecked(prefs.isExpiryReminderEnabled());

        switchDark.setOnCheckedChangeListener((btn, checked) -> {
            prefs.setDarkMode(checked);
            AppCompatDelegate.setDefaultNightMode(
                checked ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);
        });

        switchNotif.setOnCheckedChangeListener((btn, checked) ->
            prefs.setPushNotificationsEnabled(checked));

        switchExpiry.setOnCheckedChangeListener((btn, checked) ->
            prefs.setExpiryReminderEnabled(checked));

        view.findViewById(R.id.item_privacy).setOnClickListener(v ->
            showPolicyDialog("Privacy Policy", getPrivacyPolicyText()));

        view.findViewById(R.id.item_terms).setOnClickListener(v ->
            showPolicyDialog("Terms of Service", getTermsOfServiceText()));
    }

    private void showPolicyDialog(String title, String content) {
        // Create scrollable text view
        android.widget.TextView tv = new android.widget.TextView(requireContext());
        tv.setText(content);
        tv.setTextSize(14f);
        tv.setTextColor(getResources().getColor(R.color.text_secondary));
        tv.setPadding(48, 24, 48, 24);
        tv.setLineSpacing(0f, 1.25f);

        android.widget.ScrollView sv = new android.widget.ScrollView(requireContext());
        sv.addView(tv);

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(sv)
            .setPositiveButton("Close", null)
            .show();
    }

    private String getPrivacyPolicyText() {
        return "SmartBusPass Privacy Policy\n" +
                "Effective Date: June 2, 2026\n\n" +
                "At SmartBusPass, we are committed to protecting your privacy. This policy outlines how we collect, use, and safeguard your personal information.\n\n" +
                "1. Information We Collect\n" +
                "- Personal details: Full name, email address, phone number, and avatar image.\n" +
                "- Bus Pass details: Purchased routes, pass types, active duration, and purchase transactions.\n" +
                "- Push Notification token (FCM token): Used to deliver real-time notifications about your pass status and expiry reminders.\n\n" +
                "2. How We Use Your Information\n" +
                "- To generate secure QR codes representing your bus pass.\n" +
                "- To verify your pass legitimacy via the Conductor's verification dashboard.\n" +
                "- To send you expiry alerts and system notifications.\n\n" +
                "3. Information Sharing\n" +
                "We do not sell or share your personal data with third-party advertising companies. Your data is solely used to facilitate bus pass purchases and conductor validations.\n\n" +
                "4. Data Security\n" +
                "We store all user profile and pass details securely in Firebase Firestore. We employ industry-standard encryption protocols to protect your data in transit and at rest.\n\n" +
                "5. Contact Us\n" +
                "For any privacy questions, email support@smartbuspass.com.";
    }

    private String getTermsOfServiceText() {
        return "SmartBusPass Terms of Service\n" +
                "Welcome to SmartBusPass! By accessing or using our application, you agree to comply with and be bound by the following terms.\n\n" +
                "1. Account Registration\n" +
                "- You must provide accurate registration details (name, email, phone).\n" +
                "- Your account is personal and cannot be shared with other commuters.\n\n" +
                "2. Bus Pass Purchasing & Verification\n" +
                "- Purchases are processed via secure simulation gateways.\n" +
                "- All passes must be verified via the Conductor by presenting the generated QR code on this app.\n" +
                "- Commuters without a valid QR code or with an expired pass will not be permitted to board the bus.\n\n" +
                "3. Abuse & Restrictions\n" +
                "- Any attempt to duplicate, manipulate, or forge pass QR codes is strictly prohibited and will result in immediate account termination.\n" +
                "- Commuters must behave respectfully to bus staff and other passengers.\n\n" +
                "4. Limitation of Liability\n" +
                "- SmartBusPass is not responsible for transit delays, schedule changes, or service availability governed by the college transport department.\n\n" +
                "5. Modifications\n" +
                "- We reserve the right to amend these terms at any time. Continued use of the app constitutes acceptance of revised terms.";
    }
}
