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
import androidx.lifecycle.ViewModelProvider;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Payment;
import com.example.creditcardexpensetracker.logic.Money;
import com.example.creditcardexpensetracker.ui.viewmodel.MemberViewModel;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Formatters;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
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
    MemberViewModel viewModel;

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

        viewModel = new ViewModelProvider(this).get(MemberViewModel.class);
        viewModel.getMember(AppSession.currentMemberId, me -> {
            if (me == null) {
                finish();
                return;
            }
            tvPayingAs.setText(getString(R.string.fmt_paying_as, me.name));
        });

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
        BigDecimal amount = Money.parse(etAmount.getText().toString());
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2) {
            tilAmount.setError(getString(R.string.err_amount));
            return;
        }

        Payment p = new Payment();
        p.memberId = AppSession.currentMemberId;
        p.date = date.toString();
        p.amountPaisa = Money.toPaisa(amount);
        p.note = etNote.getText().toString().trim();
        btnSubmit.setEnabled(false);

        Uri uri = receiptUri;
        viewModel.runInBackground(() -> {
            if (uri != null) p.receiptPath = copyReceipt(uri);
            runOnUiThread(() -> viewModel.addPayment(p, ok -> {
                if (ok) {
                    Toast.makeText(this, R.string.msg_payment_saved, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    btnSubmit.setEnabled(true);
                }
            }));
        });
    }

    private String copyReceipt(Uri uri) {
        File dir = new File(getFilesDir(), "receipts");
        dir.mkdirs();
        File out = new File(dir, "receipt_" + System.currentTimeMillis() + ".jpg");
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream os = new FileOutputStream(out)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                os.write(buf, 0, n);
            }
            return out.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }
}
