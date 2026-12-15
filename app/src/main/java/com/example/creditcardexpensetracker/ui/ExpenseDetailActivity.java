package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.ui.viewmodel.ExpenseViewModel;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.example.creditcardexpensetracker.util.Formatters;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ExpenseDetailActivity extends AppCompatActivity {

    ExpenseViewModel viewModel;
    long expenseId;
    String memberName;
    Expense expense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);
        UiUtils.fixInsets(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);
        expenseId = getIntent().getLongExtra(Extras.EXTRA_EXPENSE_ID, -1);
        memberName = getIntent().getStringExtra(Extras.EXTRA_MEMBER_NAME);

        findViewById(R.id.btnDtEdit).setOnClickListener(v -> withPin(this::openEdit));
        findViewById(R.id.btnDtDelete).setOnClickListener(v -> withPin(this::confirmDelete));
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.getExpense(expenseId, e -> {
            if (e == null) {
                Toast.makeText(this, R.string.msg_expense_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            expense = e;
            show(e);
        });
    }

    private void setText(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }

    private void show(Expense e) {
        setText(R.id.tvDtDescription, e.description);
        setText(R.id.tvDtAmountBig, Formatters.pkr(e.totalPaisa));
        setText(R.id.tvDtMember, memberName == null ? "" : memberName);
        setText(R.id.tvDtDate, Formatters.date(e.date));
        setText(R.id.tvDtDue, Formatters.date(e.dueDate));
        setText(R.id.tvDtType, getString(e.isForeign() ? R.string.type_foreign : R.string.type_local));
        setText(R.id.tvDtTotal, Formatters.pkr(e.totalPaisa));

        int foreignRows = e.isForeign() ? View.VISIBLE : View.GONE;
        findViewById(R.id.rowCurrency).setVisibility(foreignRows);
        findViewById(R.id.rowBase).setVisibility(foreignRows);
        findViewById(R.id.rowFtf).setVisibility(foreignRows);
        findViewById(R.id.rowFed).setVisibility(foreignRows);
        findViewById(R.id.rowAdvTax).setVisibility(foreignRows);
        findViewById(R.id.rowItTax).setVisibility(e.isForeign() && e.itService ? View.VISIBLE : View.GONE);
        if (e.isForeign()) {
            setText(R.id.tvDtCurrency, getString(R.string.fmt_foreign, e.currency, e.amountForeign, e.fxRate));
            setText(R.id.tvDtBase, Formatters.pkr(e.basePaisa));
            setText(R.id.tvDtFtf, Formatters.pkr(e.ftfPaisa));
            setText(R.id.tvDtFed, Formatters.pkr(e.fedPaisa));
            setText(R.id.tvDtAdv, Formatters.pkr(e.advTaxPaisa));
            setText(R.id.tvDtIt, Formatters.pkr(e.itTaxPaisa));
        }
    }

    private void withPin(Runnable action) {
        if (AppSession.adminUnlocked) {
            action.run();
            return;
        }
        PinDialog.show(this, () -> {
            AppSession.adminUnlocked = true;
            action.run();
        });
    }

    private void openEdit() {
        Intent intent = new Intent(this, AddEditExpenseActivity.class);
        intent.putExtra(Extras.EXTRA_EXPENSE_ID, expenseId);
        startActivity(intent);
    }

    private void confirmDelete() {
        if (expense == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_expense_title)
                .setMessage(R.string.dialog_delete_expense_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (d, w) -> viewModel.delete(expense, v -> {
                    FirebaseHelper.logActivity("Expense deleted: " + expense.description);
                    Toast.makeText(this, R.string.msg_expense_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                }))
                .show();
    }
}
