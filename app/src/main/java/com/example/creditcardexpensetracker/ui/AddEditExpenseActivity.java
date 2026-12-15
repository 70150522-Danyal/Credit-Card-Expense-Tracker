package com.example.creditcardexpensetracker.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.AppRepository;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.logic.DueDates;
import com.example.creditcardexpensetracker.logic.FeeBreakdown;
import com.example.creditcardexpensetracker.logic.FeeRates;
import com.example.creditcardexpensetracker.logic.Fees;
import com.example.creditcardexpensetracker.logic.Money;
import com.example.creditcardexpensetracker.ui.viewmodel.ExpenseViewModel;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.example.creditcardexpensetracker.util.Formatters;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class AddEditExpenseActivity extends AppCompatActivity {

    TextInputLayout tilMember, tilDescription, tilAmount, tilFxRate;
    MaterialAutoCompleteTextView actvMember, actvCurrency;
    TextInputEditText etDate, etDescription, etAmount, etFxRate;
    CheckBox cbIt;
    View layoutForeign;
    TextView tvBase, tvFtf, tvFed, tvAdv, tvIt, tvTotal, tvDue;

    List<Member> members = new ArrayList<>();
    long memberId = -1;
    String currency = "PKR";
    LocalDate date = LocalDate.now();
    Expense editing;
    FeeRates rates = new FeeRates();
    ExpenseViewModel viewModel;
    MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_expense);
        UiUtils.fixInsets(this);

        if (!AppSession.adminUnlocked) {
            Toast.makeText(this, R.string.msg_admin_only, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);
        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilMember = findViewById(R.id.tilMember);
        tilDescription = findViewById(R.id.tilDescription);
        tilAmount = findViewById(R.id.tilAmount);
        tilFxRate = findViewById(R.id.tilFxRate);
        actvMember = findViewById(R.id.actvMember);
        actvCurrency = findViewById(R.id.actvCurrency);
        etDate = findViewById(R.id.etExpenseDate);
        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);
        etFxRate = findViewById(R.id.etFxRate);
        cbIt = findViewById(R.id.cbItService);
        layoutForeign = findViewById(R.id.layoutForeignFields);
        tvBase = findViewById(R.id.tvPreviewBase);
        tvFtf = findViewById(R.id.tvPreviewFtf);
        tvFed = findViewById(R.id.tvPreviewFed);
        tvAdv = findViewById(R.id.tvPreviewAdvTax);
        tvIt = findViewById(R.id.tvPreviewItTax);
        tvTotal = findViewById(R.id.tvPreviewTotal);
        tvDue = findViewById(R.id.tvPreviewDueDate);

        viewModel.getMembers().observe(this, list -> {
            members = list;
            String[] names = new String[members.size()];
            for (int i = 0; i < members.size(); i++) names[i] = members.get(i).name;
            actvMember.setSimpleItems(names);
            if (editing != null) showMemberName();
        });
        actvMember.setOnItemClickListener((p, v, pos, id) -> memberId = members.get(pos).id);

        viewModel.getSettings(s -> {
            rates = AppRepository.ratesFrom(s);
            updatePreview();
        });

        actvCurrency.setText(currency, false);
        actvCurrency.setOnItemClickListener((p, v, pos, id) -> {
            currency = getResources().getStringArray(R.array.currencies)[pos];
            layoutForeign.setVisibility(currency.equals("PKR") ? View.GONE : View.VISIBLE);
            updatePreview();
        });

        etDate.setOnClickListener(v -> pickDate());

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updatePreview();
            }
        };
        etAmount.addTextChangedListener(watcher);
        etFxRate.addTextChangedListener(watcher);
        cbIt.setOnCheckedChangeListener((b, checked) -> updatePreview());

        toolbar.getMenu().findItem(R.id.action_delete).setVisible(false);
        long id = getIntent().getLongExtra(Extras.EXTRA_EXPENSE_ID, -1);
        if (id != -1) {
            viewModel.getExpense(id, e -> {
                if (e == null) return;
                editing = e;
                toolbar.setTitle(R.string.edit_expense_title);
                toolbar.getMenu().findItem(R.id.action_delete).setVisible(true);
                fillForm();
            });
        }
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_delete) {
                confirmDelete();
                return true;
            }
            return false;
        });

        etDate.setText(Formatters.date(date.toString()));
        findViewById(R.id.btnSaveExpense).setOnClickListener(v -> save());
        updatePreview();
    }

    private void showMemberName() {
        for (Member m : members) {
            if (m.id == memberId) actvMember.setText(m.name, false);
        }
    }

    private void fillForm() {
        memberId = editing.memberId;
        showMemberName();
        date = LocalDate.parse(editing.date);
        etDate.setText(Formatters.date(date.toString()));
        etDescription.setText(editing.description);
        currency = editing.currency;
        actvCurrency.setText(currency, false);
        etAmount.setText(editing.amountForeign);
        if (editing.isForeign()) {
            layoutForeign.setVisibility(View.VISIBLE);
            etFxRate.setText(editing.fxRate);
            cbIt.setChecked(editing.itService);
        }
        updatePreview();
    }

    private void pickDate() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build();
        picker.addOnPositiveButtonClickListener(sel -> {
            date = Instant.ofEpochMilli(sel).atZone(ZoneOffset.UTC).toLocalDate();
            etDate.setText(Formatters.date(date.toString()));
            updatePreview();
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private FeeBreakdown calculate() {
        BigDecimal amount = Money.parse(etAmount.getText().toString());
        if (amount == null || amount.signum() <= 0) return null;
        BigDecimal fx = BigDecimal.ONE;
        if (!currency.equals("PKR")) {
            fx = Money.parse(etFxRate.getText().toString());
            if (fx == null || fx.signum() <= 0) return null;
        }
        return Fees.compute(currency, amount, fx, cbIt.isChecked(), rates);
    }

    private void updatePreview() {
        tvDue.setText(Formatters.date(DueDates.dueDate(date).toString()));
        FeeBreakdown b = calculate();
        if (b == null) {
            String dash = getString(R.string.dash);
            tvBase.setText(dash);
            tvFtf.setText(dash);
            tvFed.setText(dash);
            tvAdv.setText(dash);
            tvIt.setText(dash);
            tvTotal.setText(dash);
            return;
        }
        tvBase.setText(Formatters.pkr(Money.toPaisa(b.base)));
        tvFtf.setText(Formatters.pkr(Money.toPaisa(b.ftf)));
        tvFed.setText(Formatters.pkr(Money.toPaisa(b.fed)));
        tvAdv.setText(Formatters.pkr(Money.toPaisa(b.advTax)));
        tvIt.setText(Formatters.pkr(Money.toPaisa(b.itTax)));
        tvTotal.setText(Formatters.pkr(Money.toPaisa(b.total())));
    }

    private void save() {
        tilMember.setError(null);
        tilDescription.setError(null);
        tilAmount.setError(null);
        tilFxRate.setError(null);
        boolean ok = true;
        if (memberId == -1) {
            tilMember.setError(getString(R.string.err_required));
            ok = false;
        }
        if (etDescription.getText().toString().trim().isEmpty()) {
            tilDescription.setError(getString(R.string.err_required));
            ok = false;
        }
        if (!positive(etAmount.getText().toString())) {
            tilAmount.setError(getString(R.string.err_amount));
            ok = false;
        }
        if (!currency.equals("PKR") && !positive(etFxRate.getText().toString())) {
            tilFxRate.setError(getString(R.string.err_number));
            ok = false;
        }
        if (!ok) return;

        FeeBreakdown b = calculate();
        if (b == null) return;
        Expense e = editing != null ? editing : new Expense();
        e.memberId = memberId;
        e.date = date.toString();
        e.description = etDescription.getText().toString().trim();
        e.currency = currency;
        e.amountForeign = Money.round2(Money.parse(etAmount.getText().toString())).toPlainString();
        if (currency.equals("PKR")) {
            e.fxRate = "1";
            e.itService = false;
        } else {
            e.fxRate = Money.parse(etFxRate.getText().toString()).toPlainString();
            e.itService = cbIt.isChecked();
        }
        e.basePaisa = Money.toPaisa(b.base);
        e.ftfPaisa = Money.toPaisa(b.ftf);
        e.fedPaisa = Money.toPaisa(b.fed);
        e.advTaxPaisa = Money.toPaisa(b.advTax);
        e.itTaxPaisa = Money.toPaisa(b.itTax);
        e.totalPaisa = Money.toPaisa(b.total());
        e.dueDate = DueDates.dueDate(date).toString();

        boolean isNew = e.id == 0;
        viewModel.save(e, v -> {
            FirebaseHelper.logActivity((isNew ? "Expense added: " : "Expense edited: ") + e.description);
            Toast.makeText(this, R.string.msg_expense_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private boolean positive(String s) {
        BigDecimal d = Money.parse(s);
        return d != null && d.signum() > 0;
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_expense_title)
                .setMessage(R.string.dialog_delete_expense_msg)
                .setPositiveButton(R.string.btn_delete, (d, w) -> viewModel.delete(editing, v -> {
                    FirebaseHelper.logActivity("Expense deleted: " + editing.description);
                    Toast.makeText(this, R.string.msg_expense_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                }))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}
