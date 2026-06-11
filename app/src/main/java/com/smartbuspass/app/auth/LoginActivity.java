package com.smartbuspass.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.smartbuspass.app.MainActivity;
import com.smartbuspass.app.R;
import com.smartbuspass.app.model.User;
import com.smartbuspass.app.utils.FirebaseHelper;
import com.smartbuspass.app.utils.PreferenceManager;

/**
 * Email + Google sign-in screen backed by Firebase Authentication.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout  tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton   btnSignIn, btnGoogle;
    private View             rootView;

    private FirebaseAuth     auth;
    private FirebaseHelper   firebaseHelper;
    private GoogleSignInClient googleClient;

    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // If already signed in, skip to Main
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            goToMain();
            return;
        }

        firebaseHelper = new FirebaseHelper();
        initViews();
        setupGoogleSignIn();
    }

    private void initViews() {
        rootView     = findViewById(android.R.id.content);
        tilEmail     = findViewById(R.id.til_email);
        tilPassword  = findViewById(R.id.til_password);
        etEmail      = findViewById(R.id.et_email);
        etPassword   = findViewById(R.id.et_password);
        btnSignIn    = findViewById(R.id.btn_sign_in);
        btnGoogle    = findViewById(R.id.btn_google_sign_in);

        btnSignIn.setOnClickListener(v -> attemptEmailSignIn());
        btnGoogle.setOnClickListener(v -> launchGoogleSignIn());

        findViewById(R.id.tv_forgot_password).setOnClickListener(v -> {
            String email = etEmail.getText() != null
                    ? etEmail.getText().toString().trim() : "";
            if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.setError("Enter your registered email first");
                return;
            }
            tilEmail.setError(null);
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused ->
                    Snackbar.make(rootView, "✅ Reset link sent to " + email, Snackbar.LENGTH_LONG).show())
                .addOnFailureListener(e ->
                    Snackbar.make(rootView, "Could not send reset email. Check address.", Snackbar.LENGTH_SHORT).show());
        });

        findViewById(R.id.tv_sign_up).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        // Conductor / staff entry point
        findViewById(R.id.btn_conductor_login).setOnClickListener(v -> {
            startActivity(new Intent(this,
                com.smartbuspass.app.conductor.ConductorLoginActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void attemptEmailSignIn() {
        String email    = etEmail.getText()    != null ? etEmail.getText().toString().trim()    : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilEmail.setError(null);
        tilPassword.setError(null);

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.error_empty_email));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError(getString(R.string.error_empty_password));
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_password_short));
            return;
        }

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                setLoading(false);
                if (task.isSuccessful()) {
                    goToMain();
                } else {
                    Snackbar.make(rootView, getString(R.string.error_auth_failed), Snackbar.LENGTH_LONG).show();
                }
            });
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build();
        googleClient = GoogleSignIn.getClient(this, gso);

        googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                try {
                    GoogleSignInAccount account = task.getResult(ApiException.class);
                    firebaseAuthWithGoogle(account.getIdToken());
                } catch (ApiException e) {
                    setLoading(false);
                    Snackbar.make(rootView, getString(R.string.error_auth_failed), Snackbar.LENGTH_SHORT).show();
                }
            });
    }

    private void launchGoogleSignIn() {
        setLoading(true);
        googleSignInLauncher.launch(googleClient.getSignInIntent());
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
            .addOnCompleteListener(task -> {
                setLoading(false);
                if (task.isSuccessful()) {
                    goToMain();
                } else {
                    Snackbar.make(rootView, getString(R.string.error_auth_failed), Snackbar.LENGTH_SHORT).show();
                }
            });
    }

    private void setLoading(boolean loading) {
        btnSignIn.setEnabled(!loading);
        btnGoogle.setEnabled(!loading);
        btnSignIn.setText(loading ? getString(R.string.loading) : getString(R.string.sign_in));
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }
}
