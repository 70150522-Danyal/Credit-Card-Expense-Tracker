package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.data.Payment;
import com.example.creditcardexpensetracker.ui.adapters.ExpenseListAdapter;
import com.example.creditcardexpensetracker.ui.adapters.PaymentAdapter;
import com.example.creditcardexpensetracker.ui.sample.SampleData;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.Formatters;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemberTabActivity extends AppCompatActivity implements ExpenseListAdapter.Listener {

    MaterialToolbar toolbar;
    ChipGroup chipGroup;
    TextView tvBanner, tvEmpty, tvDueByLabel, tvDueBy, tvOverdue, tvOutstandingLabel, tvOutstanding;
    TabLayout tabs;
    RecyclerView rvExpenses, rvPayments;
    ExtendedFloatingActionButton fab;

    ExpenseListAdapter expenseAdapter;
    PaymentAdapter paymentAdapter;

    long viewingId;
    boolean showExpenses = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_tab);
        UiUtils.fixInsets(this);

        if (AppSession.currentMemberId == -1) {
            startActivity(new Intent(this, WhoAreYouActivity.class));
            finish();
            return;
        }

        toolbar = findViewById(R.id.toolbar);
        chipGroup = findViewById(R.id.chipGroupMembers);
        tvBanner = findViewById(R.id.tvReadOnlyBanner);
        tvEmpty = findViewById(R.id.tvEmptyState);
        tvDueByLabel = findViewById(R.id.tvDueByLabel);
        tvDueBy = findViewById(R.id.tvDueByAmount);
        tvOverdue = findViewById(R.id.tvOverdueAmount);
        tvOutstandingLabel = findViewById(R.id.tvOutstandingLabel);
        tvOutstanding = findViewById(R.id.tvOutstandingAmount);
        tabs = findViewById(R.id.tabLayoutLists);
        rvExpenses = findViewById(R.id.rvExpenses);
        rvPayments = findViewById(R.id.rvPayments);
        fab = findViewById(R.id.fabRecordPayment);

        viewingId = getIntent().getLongExtra(Extras.EXTRA_VIEWING_MEMBER_ID, AppSession.currentMemberId);

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_admin) {
                openAdmin();
                return true;
            } else if (item.getItemId() == R.id.action_switch_person) {
                AppSession.currentMemberId = -1;
                AppSession.adminUnlocked = false;
                startActivity(new Intent(this, WhoAreYouActivity.class));
                finish();
                return true;
            }
            return false;
        });

        expenseAdapter = new ExpenseListAdapter(this);
        rvExpenses.setAdapter(expenseAdapter);
        paymentAdapter = new PaymentAdapter(p -> {
            Intent i = new Intent(this, ReceiptViewerActivity.class);
            i.putExtra(Extras.EXTRA_RECEIPT_PATH, p.receiptPath);
            startActivity(i);
        });
        rvPayments.setAdapter(paymentAdapter);

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showExpenses = tab.getPosition() == 0;
                refresh();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            Chip chip = group.findViewById(ids.get(0));
            viewingId = (long) chip.getTag();
            refresh();
        });

        fab.setOnClickListener(v -> startActivity(new Intent(this, RecordPaymentActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (AppSession.currentMemberId == -1) return;
        toolbar.setTitle(SampleData.cardName);
        buildChips();
        refresh();
    }

    private void buildChips() {
        chipGroup.removeAllViews();
        for (Member m : SampleData.activeMembers()) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(m.name);
            chip.setTag(m.id);
            chip.setCheckable(true);
            chipGroup.addView(chip);
            if (m.id == viewingId) chip.setChecked(true);
        }
    }

    private void refresh() {
        Member viewing = SampleData.getMember(viewingId);
        if (viewing == null) return;
        boolean readOnly = viewingId != AppSession.currentMemberId;

        if (readOnly) {
            tvBanner.setVisibility(View.VISIBLE);
            tvBanner.setText(getString(R.string.fmt_read_only, viewing.name));
            fab.hide();
        } else {
            tvBanner.setVisibility(View.GONE);
            fab.show();
        }

        long[] s = SampleData.summaryFor(viewingId);
        tvDueByLabel.setText(getString(R.string.fmt_due_by, "9 Jan"));
        tvDueBy.setText(Formatters.pkr(s[0]));
        tvOverdue.setText(Formatters.pkr(s[1]));
        tvOutstandingLabel.setText(R.string.label_outstanding);
        tvOutstanding.setText(Formatters.pkr(s[2]));

        List<Expense> expenses = SampleData.expensesFor(viewingId);
        Collections.sort(expenses, (a, b) -> a.dueDate.compareTo(b.dueDate));
        List<ExpenseListAdapter.Row> rows = new ArrayList<>();
        Map<Long, String> names = new HashMap<>();
        for (Expense e : expenses) {
            long paid = SampleData.paidFor(e.id);
            int status = ExpenseListAdapter.UNPAID;
            if (paid >= e.totalPaisa) status = ExpenseListAdapter.PAID;
            else if (paid > 0) status = ExpenseListAdapter.PARTIAL;
            rows.add(new ExpenseListAdapter.Row(e, paid, status));
            names.put(e.id, e.description);
        }
        expenseAdapter.setRows(rows, readOnly);

        List<Payment> payments = SampleData.paymentsFor(viewingId);
        paymentAdapter.setPayments(payments, names);

        rvExpenses.setVisibility(showExpenses ? View.VISIBLE : View.GONE);
        rvPayments.setVisibility(showExpenses ? View.GONE : View.VISIBLE);
        boolean empty = showExpenses ? rows.isEmpty() : payments.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void openAdmin() {
        if (AppSession.adminUnlocked) {
            startActivity(new Intent(this, AdminActivity.class));
            return;
        }
        PinDialog.show(this, pin -> pin.equals(SampleData.pin), () -> {
            AppSession.adminUnlocked = true;
            startActivity(new Intent(this, AdminActivity.class));
        });
    }

    @Override
    public void onExpenseClick(ExpenseListAdapter.Row row) {
        boolean canMark = viewingId == AppSession.currentMemberId && row.status != ExpenseListAdapter.PAID;
        ExpenseDetailBottomSheet sheet = ExpenseDetailBottomSheet.newInstance(row.expense.id, row.paid, row.status, canMark);
        sheet.show(getSupportFragmentManager(), "detail");
    }

    @Override
    public void onMarkPaid(ExpenseListAdapter.Row row) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_mark_paid_title)
                .setMessage(getString(R.string.fmt_mark_paid_msg, row.expense.description, Formatters.pkr(row.remaining())))
                .setPositiveButton(R.string.btn_yes, (d, w) ->
                        Snackbar.make(findViewById(R.id.fabRecordPayment), R.string.msg_marked_paid, Snackbar.LENGTH_SHORT).show())
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    public void markPaidFromSheet(long expenseId) {
        for (int i = 0; i < SampleData.expenses.size(); i++) {
            Expense e = SampleData.expenses.get(i);
            if (e.id == expenseId) {
                long paid = SampleData.paidFor(e.id);
                onMarkPaid(new ExpenseListAdapter.Row(e, paid, ExpenseListAdapter.PARTIAL));
                return;
            }
        }
    }
}
