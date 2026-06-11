package com.smartbuspass.app.conductor;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartbuspass.app.R;
import com.smartbuspass.app.auth.LoginActivity;
import com.smartbuspass.app.model.User;
import com.smartbuspass.app.utils.Constants;

/**
 * Separate login screen for bus conductors / staff.
 * After Firebase Auth, verifies the user's role in Firestore.
 * Only users with role == "conductor" are admitted.
 */
public class ConductorLoginActivity extends AppCompatActivity {

    private TextInputLayout   tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton    btnSignIn;
    private View              rootView;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conductor_login);

        auth    = FirebaseAuth.getInstance();
        rootView = findViewById(android.R.id.content);
        tilEmail  = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        etEmail   = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnSignIn  = findViewById(R.id.btn_conductor_sign_in);

        btnSignIn.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.tv_back_to_student).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
    }

    private void attemptLogin() {
        String email    = etEmail.getText()    != null ? etEmail.getText().toString().trim()    : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilEmail.setError(null);
        tilPassword.setError(null);

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email"); return;
        }
        if (password.length() < 6) {
            tilPassword.setError("Password too short"); return;
        }

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    setLoading(false);
                    Snackbar.make(rootView, "Login failed. Check credentials.", Snackbar.LENGTH_LONG).show();
                    return;
                }
                // Verify conductor role in Firestore
                String uid = auth.getCurrentUser().getUid();
                FirebaseFirestore.getInstance()
                    .collection(Constants.COLLECTION_USERS)
                    .document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        setLoading(false);
                        User user = doc.toObject(User.class);
                        if (user != null && user.isConductor()) {
                            // ✅ Valid conductor — go to dashboard
                            Intent intent = new Intent(this, ConductorDashboardActivity.class);
                            intent.putExtra("conductorName", user.getFullName());
                            startActivity(intent);
                            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                            finish();
                        } else {
                            // ❌ Not a conductor account
                            auth.signOut();
                            Snackbar.make(rootView,
                                "❌ This account is not registered as a conductor.\nContact your IT admin.",
                                Snackbar.LENGTH_LONG).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        setLoading(false);
                        auth.signOut();
                        Snackbar.make(rootView, "Could not verify role. Try again.", Snackbar.LENGTH_SHORT).show();
                    });
            });
    }

    private void setLoading(boolean loading) {
        btnSignIn.setEnabled(!loading);
        btnSignIn.setText(loading ? "Verifying…" : "Sign In as Conductor");
    }
}
