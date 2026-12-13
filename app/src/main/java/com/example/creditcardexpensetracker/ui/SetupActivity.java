package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.ui.viewmodel.SetupViewModel;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SetupActivity extends AppCompatActivity {

    TextInputLayout tilAdminName, tilCardName, tilPin, tilPinConfirm;
    TextInputEditText etAdminName, etCardName, etPin, etPinConfirm;
    Button btnContinue;
    SetupViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);
        UiUtils.fixInsets(this);
        viewModel = new ViewModelProvider(this).get(SetupViewModel.class);

        tilAdminName = findViewById(R.id.tilAdminName);
        tilCardName = findViewById(R.id.tilCardName);
        tilPin = findViewById(R.id.tilPin);
        tilPinConfirm = findViewById(R.id.tilPinConfirm);
        etAdminName = findViewById(R.id.etAdminName);
        etCardName = findViewById(R.id.etCardName);
        etPin = findViewById(R.id.etPin);
        etPinConfirm = findViewById(R.id.etPinConfirm);
        btnContinue = findViewById(R.id.btnSetupContinue);

        btnContinue.setOnClickListener(v -> save());

        findViewById(R.id.btnUseDemo).setOnClickListener(v -> {
            btnContinue.setEnabled(false);
            v.setEnabled(false);
            viewModel.setupDemo(r -> {
                Toast.makeText(this, R.string.msg_demo_setup, Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, WhoAreYouActivity.class));
                finish();
            });
        });
    }

    private void save() {
        String name = etAdminName.getText().toString().trim();
        String card = etCardName.getText().toString().trim();
        String pin = etPin.getText().toString();
        String pin2 = etPinConfirm.getText().toString();

        tilAdminName.setError(null);
        tilCardName.setError(null);
        tilPin.setError(null);
        tilPinConfirm.setError(null);

        boolean ok = true;
        if (name.isEmpty()) {
            tilAdminName.setError(getString(R.string.err_required));
            ok = false;
        }
        if (card.isEmpty()) {
            tilCardName.setError(getString(R.string.err_required));
            ok = false;
        }
        if (pin.length() < 4 || pin.length() > 6) {
            tilPin.setError(getString(R.string.err_pin_length));
            ok = false;
        } else if (!pin.equals(pin2)) {
            tilPinConfirm.setError(getString(R.string.err_pin_match));
            ok = false;
        }
        if (!ok) return;

        btnContinue.setEnabled(false);
        viewModel.setup(name, card, pin, id -> {
            startActivity(new Intent(this, WhoAreYouActivity.class));
            finish();
        });
    }
}
