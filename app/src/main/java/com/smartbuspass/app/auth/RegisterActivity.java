package com.smartbuspass.app.auth;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smartbuspass.app.MainActivity;
import com.smartbuspass.app.R;
import com.smartbuspass.app.model.User;
import com.smartbuspass.app.utils.FirebaseHelper;

/**
 * Registration screen: creates Firebase Auth account + Firestore user doc,
 * then fires a welcome notification like real apps do.
 */
public class RegisterActivity extends AppCompatActivity {

    private static final String CHANNEL_ID   = "smartbuspass_channel";
    private static final int    WELCOME_NOTIF = 2001;

    private TextInputLayout   tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private MaterialButton    btnRegister;

    private FirebaseAuth   auth;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth           = FirebaseAuth.getInstance();
        firebaseHelper = new FirebaseHelper();

        tilName            = findViewById(R.id.til_name);
        tilEmail           = findViewById(R.id.til_email);
        tilPassword        = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);
        etName             = findViewById(R.id.et_name);
        etEmail            = findViewById(R.id.et_email);
        etPassword         = findViewById(R.id.et_password);
        etConfirmPassword  = findViewById(R.id.et_confirm_password);
        btnRegister        = findViewById(R.id.btn_register);

        btnRegister.setOnClickListener(v -> attemptRegister());

        findViewById(R.id.tv_sign_in).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
    }

    private void attemptRegister() {
        String name     = etName.getText()            != null ? etName.getText().toString().trim()            : "";
        String email    = etEmail.getText()           != null ? etEmail.getText().toString().trim()           : "";
        String password = etPassword.getText()        != null ? etPassword.getText().toString().trim()        : "";
        String confirm  = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        if (TextUtils.isEmpty(name)) {
            tilName.setError(getString(R.string.error_empty_name)); return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_invalid_email)); return;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_password_short)); return;
        }
        if (!password.equals(confirm)) {
            tilConfirmPassword.setError(getString(R.string.error_passwords_mismatch)); return;
        }

        setLoading(true);
        final String finalName  = name;
        final String finalEmail = email;

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser fbUser = auth.getCurrentUser();
                    if (fbUser != null) {
                        User user = new User(fbUser.getUid(), finalName, finalEmail);
                        firebaseHelper.createUserDocument(user, new FirebaseHelper.OnCompleteListener() {
                            @Override
                            public void onSuccess() {
                                setLoading(false);
                                // ✅ Fire welcome notification (like real apps)
                                fireWelcomeNotification(finalName);
                                goToMain();
                            }
                            @Override
                            public void onFailure(Exception e) {
                                setLoading(false);
                                fireWelcomeNotification(finalName); // still welcome
                                goToMain();
                            }
                        });
                    }
                } else {
                    setLoading(false);
                    String errMsg = task.getException() != null
                            ? task.getException().getMessage()
                            : getString(R.string.error_auth_failed);
                    Snackbar.make(btnRegister, errMsg, Snackbar.LENGTH_LONG).show();
                }
            });
    }

    // ── Welcome notification ────────────────────────────────────────────────

    private void fireWelcomeNotification(String name) {
        createNotificationChannel();

        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Welcome to SmartBusPass! 🎉")
            .setContentText("Hi " + name + "! Your account is ready. Buy your first student pass now.")
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText("Hi " + name + "! 👋\n\nYour SmartBusPass account is all set.\n" +
                         "Tap to buy your first student bus pass from JCEP."))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi);

        try {
            NotificationManagerCompat.from(this).notify(WELCOME_NOTIF, builder.build());
        } catch (SecurityException ignored) {
            // POST_NOTIFICATIONS not granted on Android 13+ — silently skip
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "SmartBusPass Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Bus pass alerts and reminders");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    private void setLoading(boolean loading) {
        btnRegister.setEnabled(!loading);
        btnRegister.setText(loading ? getString(R.string.loading) : getString(R.string.sign_up));
    }
}
