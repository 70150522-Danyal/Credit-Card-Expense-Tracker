package com.example.creditcardexpensetracker.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.data.Payment;
import com.example.creditcardexpensetracker.ui.sample.SampleData;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Formatters;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class RecordPaymentActivity extends AppCompatActivity {

    TextInputLayout tilAmount;
    TextInputEditText etAmount, etDate, etNote;
    ImageView ivPreview;
    Button btnAttach, btnRemove, btnSubmit;

    LocalDate date = LocalDate.now();
    Uri receiptUri;

    ActivityResultLauncher<PickVisualMediaRequest> pickImage = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    receiptUri = uri;
                    showReceipt();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_payment);
        UiUtils.fixInsets(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvPayingAs = findViewById(R.id.tvPayingAs);
        tilAmount = findViewById(R.id.tilPaymentAmount);
        etAmount = findViewById(R.id.etPaymentAmount);
        etDate = findViewById(R.id.etPaymentDate);
        etNote = findViewById(R.id.etPaymentNote);
        ivPreview = findViewById(R.id.ivReceiptPreview);
        btnAttach = findViewById(R.id.btnAttachReceipt);
        btnRemove = findViewById(R.id.btnRemoveReceipt);
        btnSubmit = findViewById(R.id.btnSubmitPayment);

        Member me = SampleData.getMember(AppSession.currentMemberId);
        if (me == null) {
            finish();
            return;
        }
        tvPayingAs.setText(getString(R.string.fmt_paying_as, me.name));

        etDate.setText(Formatters.date(date.toString()));
        etDate.setOnClickListener(v -> pickDate());
        findViewById(R.id.tilPaymentDate).setOnClickListener(v -> pickDate());

        btnAttach.setOnClickListener(v -> pickImage.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        btnRemove.setOnClickListener(v -> {
            receiptUri = null;
            showReceipt();
        });
        btnSubmit.setOnClickListener(v -> save());
    }

    private void pickDate() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build();
        picker.addOnPositiveButtonClickListener(sel -> {
            date = Instant.ofEpochMilli(sel).atZone(ZoneOffset.UTC).toLocalDate();
            etDate.setText(Formatters.date(date.toString()));
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private void showReceipt() {
        if (receiptUri == null) {
            ivPreview.setVisibility(View.GONE);
            btnRemove.setVisibility(View.GONE);
        } else {
            ivPreview.setImageURI(receiptUri);
            ivPreview.setVisibility(View.VISIBLE);
            btnRemove.setVisibility(View.VISIBLE);
        }
    }

    private void save() {
        tilAmount.setError(null);
        double amount;
        try {
            amount = Double.parseDouble(etAmount.getText().toString());
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (amount <= 0) {
            tilAmount.setError(getString(R.string.err_amount));
            return;
        }

        Payment p = new Payment();
        p.id = SampleData.nextId();
        p.memberId = AppSession.currentMemberId;
        p.date = date.toString();
        p.amountPaisa = Math.round(amount * 100);
        p.note = etNote.getText().toString().trim();
        p.receiptPath = receiptUri == null ? null : receiptUri.toString();
        SampleData.payments.add(p);

        Toast.makeText(this, R.string.msg_payment_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
