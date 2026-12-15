package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.model.UserProfile;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    TextInputLayout tilEmail, tilPassword;
    TextInputEditText etEmail, etPassword;
    CheckBox cbRemember;
    ProgressBar progress;
    Button btnLogin;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        UiUtils.fixInsets(this);
        auth = FirebaseAuth.getInstance();

        tilEmail = findViewById(R.id.tilLoginEmail);
        tilPassword = findViewById(R.id.tilLoginPassword);
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        cbRemember = findViewById(R.id.cbRememberEmail);
        progress = findViewById(R.id.progressLogin);
        btnLogin = findViewById(R.id.btnLogin);

        boolean remember = AppSession.getBool(this, AppSession.KEY_REMEMBER_EMAIL, false);
        cbRemember.setChecked(remember);
        if (remember) {
            etEmail.setText(AppSession.prefs(this).getString(AppSession.KEY_SAVED_EMAIL, ""));
        }
        String passedEmail = getIntent().getStringExtra(Extras.EXTRA_EMAIL);
        if (passedEmail != null) {
            etEmail.setText(passedEmail);
        }

        btnLogin.setOnClickListener(v -> login());
        findViewById(R.id.btnGoSignUp).setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void login() {
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        tilEmail.setError(null);
        tilPassword.setError(null);

        boolean ok = true;
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email));
            ok = false;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_length));
            ok = false;
        }
        if (!ok) return;

        AppSession.putBool(this, AppSession.KEY_REMEMBER_EMAIL, cbRemember.isChecked());
        AppSession.prefs(this).edit().putString(AppSession.KEY_SAVED_EMAIL, cbRemember.isChecked() ? email : "").apply();

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> loadNameAndOpenHome(result.getUser().getUid(), email))
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, getString(R.string.fmt_auth_failed, e.getMessage()), Toast.LENGTH_LONG).show();
                });
    }

    private void loadNameAndOpenHome(String uid, String email) {
        FirebaseHelper.users().document(uid).get()
                .addOnSuccessListener(doc -> {
                    String name = email;
                    try {
                        UserProfile profile = doc.toObject(UserProfile.class);
                        if (profile != null && profile.getName() != null) name = profile.getName();
                    } catch (Exception e) {
                        name = email;
                    }
                    openHome(name);
                })
                .addOnFailureListener(e -> openHome(email));
    }

    private void openHome(String name) {
        AppSession.setUserName(this, name);
        FirebaseHelper.logActivity(name + " logged in");
        Toast.makeText(this, R.string.msg_login_ok, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(Extras.EXTRA_USER_NAME, name);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }
}
