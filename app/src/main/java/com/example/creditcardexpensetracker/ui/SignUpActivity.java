package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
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

public class SignUpActivity extends AppCompatActivity {

    TextInputLayout tilName, tilEmail, tilPhone, tilPassword, tilConfirm;
    TextInputEditText etName, etEmail, etPhone, etPassword, etConfirm;
    ProgressBar progress;
    Button btnSignUp;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        UiUtils.fixInsets(this);
        auth = FirebaseAuth.getInstance();

        tilName = findViewById(R.id.tilSignUpName);
        tilEmail = findViewById(R.id.tilSignUpEmail);
        tilPhone = findViewById(R.id.tilSignUpPhone);
        tilPassword = findViewById(R.id.tilSignUpPassword);
        tilConfirm = findViewById(R.id.tilSignUpConfirm);
        etName = findViewById(R.id.etSignUpName);
        etEmail = findViewById(R.id.etSignUpEmail);
        etPhone = findViewById(R.id.etSignUpPhone);
        etPassword = findViewById(R.id.etSignUpPassword);
        etConfirm = findViewById(R.id.etSignUpConfirm);
        progress = findViewById(R.id.progressSignUp);
        btnSignUp = findViewById(R.id.btnSignUp);

        btnSignUp.setOnClickListener(v -> signUp());
        findViewById(R.id.btnGoLogin).setOnClickListener(v -> finish());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void signUp() {
        String name = text(etName);
        String email = text(etEmail);
        String phone = text(etPhone);
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        boolean ok = true;
        if (name.isEmpty()) {
            tilName.setError(getString(R.string.err_required));
            ok = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email));
            ok = false;
        }
        if (!phone.matches("[0-9+]{10,13}")) {
            tilPhone.setError(getString(R.string.err_phone));
            ok = false;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_length));
            ok = false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_password_match));
            ok = false;
        }
        if (!ok) return;

        setLoading(true);
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    UserProfile profile = new UserProfile(uid, name, email, phone, System.currentTimeMillis());
                    FirebaseHelper.users().document(uid).set(profile)
                            .addOnSuccessListener(x -> openHome(name))
                            .addOnFailureListener(e -> {
                                setLoading(false);
                                Toast.makeText(this, getString(R.string.fmt_auth_failed, e.getMessage()), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, getString(R.string.fmt_auth_failed, e.getMessage()), Toast.LENGTH_LONG).show();
                });
    }

    private void openHome(String name) {
        AppSession.setUserName(this, name);
        FirebaseHelper.logActivity(name + " created an account");
        Toast.makeText(this, R.string.msg_signup_ok, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(Extras.EXTRA_USER_NAME, name);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSignUp.setEnabled(!loading);
    }
}
