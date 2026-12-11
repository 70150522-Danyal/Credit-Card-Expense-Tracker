package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.AppRepository;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.data.Payment;
import com.example.creditcardexpensetracker.logic.CycleCalc;
import com.example.creditcardexpensetracker.logic.CycleFigures;
import com.example.creditcardexpensetracker.logic.DueDates;
import com.example.creditcardexpensetracker.logic.Fifo;
import com.example.creditcardexpensetracker.logic.FifoResult;
import com.example.creditcardexpensetracker.ui.adapters.ExpenseListAdapter;
import com.example.creditcardexpensetracker.ui.adapters.PaymentAdapter;
import com.example.creditcardexpensetracker.ui.viewmodel.MemberViewModel;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.util.ArrayList;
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
    MemberViewModel viewModel;

    List<Member> members = new ArrayList<>();
    List<Expense> allExpenses = new ArrayList<>();
    List<Payment> allPayments = new ArrayList<>();
    Map<Long, ExpenseListAdapter.Row> rowsById = new HashMap<>();

    long viewingId;
    boolean showExpenses = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_tab);
        UiUtils.fixInsets(this);

        if (AppSession.currentMemberId == -1) AppSession.load(this);
        if (AppSession.currentMemberId == -1) {
            startActivity(new Intent(this, WhoAreYouActivity.class));
            finish();
            return;
        }
        viewModel = new ViewModelProvider(this).get(MemberViewModel.class);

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
            } else if (item.getItemId() == R.id.action_change_name) {
                changeNameDialog();
                return true;
            } else if (item.getItemId() == R.id.action_switch_person) {
                AppSession.logout(this);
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

        viewModel.getMembers().observe(this, list -> {
            members = list;
            buildChips();
            refresh();
        });
        viewModel.getExpenses().observe(this, list -> {
            allExpenses = list;
            refresh();
        });
        viewModel.getPayments().observe(this, list -> {
            allPayments = list;
            refresh();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel == null) return;
        viewModel.getSettings(s -> toolbar.setTitle(s.get(AppRepository.CARD_NAME)));
    }

    private Member findMember(long id) {
        for (Member m : members) {
            if (m.id == id) return m;
        }
        return null;
    }

    private void buildChips() {
        if (findMember(viewingId) == null) viewingId = AppSession.currentMemberId;
        chipGroup.removeAllViews();
        for (Member m : members) {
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
        Member viewing = findMember(viewingId);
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

        List<Expense> expenses = new ArrayList<>();
        List<Fifo.Item> items = new ArrayList<>();
        Map<Long, String> names = new HashMap<>();
        for (Expense e : allExpenses) {
            if (e.memberId != viewingId) continue;
            expenses.add(e);
            items.add(new Fifo.Item(e.id, e.dueDate, e.date, e.totalPaisa));
            names.put(e.id, e.description);
        }
        expenses.sort((a, b) -> {
            int c = a.dueDate.compareTo(b.dueDate);
            if (c != 0) return c;
            c = a.date.compareTo(b.date);
            return c != 0 ? c : Long.compare(a.id, b.id);
        });

        List<Payment> payments = new ArrayList<>();
        List<Fifo.Pay> pays = new ArrayList<>();
        for (Payment p : allPayments) {
            if (p.memberId != viewingId) continue;
            payments.add(p);
            pays.add(new Fifo.Pay(p.amountPaisa, p.linkedExpenseId));
        }

        FifoResult fifo = Fifo.apply(items, pays);
        LocalDate today = LocalDate.now();
        CycleFigures f = CycleCalc.compute(items, pays, today);

        tvDueByLabel.setText(getString(R.string.fmt_due_by, Formatters.shortDate(DueDates.upcomingNinth(today).toString())));
        tvDueBy.setText(Formatters.pkr(f.dueByUpcoming));
        tvOverdue.setText(Formatters.pkr(f.overdue));
        if (f.credit > 0) {
            tvOutstandingLabel.setText(R.string.label_credit);
            tvOutstanding.setText(Formatters.pkr(f.credit));
        } else {
            tvOutstandingLabel.setText(R.string.label_outstanding);
            tvOutstanding.setText(Formatters.pkr(f.outstanding));
        }

        List<ExpenseListAdapter.Row> rows = new ArrayList<>();
        rowsById.clear();
        for (Expense e : expenses) {
            ExpenseListAdapter.Row r = new ExpenseListAdapter.Row(e, fifo.paidFor(e.id), fifo.statusFor(e.id));
            rows.add(r);
            rowsById.put(e.id, r);
        }
        expenseAdapter.setRows(rows, readOnly);
        paymentAdapter.setPayments(payments, names);

        rvExpenses.setVisibility(showExpenses ? View.VISIBLE : View.GONE);
        rvPayments.setVisibility(showExpenses ? View.GONE : View.VISIBLE);
        boolean empty = showExpenses ? rows.isEmpty() : payments.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void changeNameDialog() {
        Member me = findMember(AppSession.currentMemberId);
        if (me == null) return;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_member_name, null);
        TextInputLayout til = view.findViewById(R.id.tilMemberName);
        TextInputEditText et = view.findViewById(R.id.etMemberName);
        et.setText(me.name);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_change_name_title)
                .setView(view)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = et.getText().toString().trim();
            if (name.isEmpty()) {
                til.setError(getString(R.string.err_required));
                return;
            }
            for (Member m : members) {
                if (m.id != me.id && m.name.equalsIgnoreCase(name)) {
                    til.setError(getString(R.string.err_member_exists));
                    return;
                }
            }
            viewModel.renameMe(me.id, name, ok -> {
                dialog.dismiss();
                if (ok) Snackbar.make(fab, R.string.msg_name_changed, Snackbar.LENGTH_SHORT).show();
            });
        }));
        dialog.show();
    }

    public ExpenseListAdapter.Row getRow(long expenseId) {
        return rowsById.get(expenseId);
    }

    private void openAdmin() {
        if (AppSession.adminUnlocked) {
            startActivity(new Intent(this, AdminActivity.class));
            return;
        }
        PinDialog.show(this, () -> {
            AppSession.adminUnlocked = true;
            startActivity(new Intent(this, AdminActivity.class));
        });
    }

    @Override
    public void onExpenseClick(ExpenseListAdapter.Row row) {
        boolean canMark = viewingId == AppSession.currentMemberId && row.status != ExpenseListAdapter.PAID;
        ExpenseDetailBottomSheet sheet = ExpenseDetailBottomSheet.newInstance(row.expense.id, canMark);
        sheet.show(getSupportFragmentManager(), "detail");
    }

    @Override
    public void onMarkPaid(ExpenseListAdapter.Row row) {
        if (row.expense.memberId != AppSession.currentMemberId) return;
        long amount = row.remaining();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_mark_paid_title)
                .setMessage(getString(R.string.fmt_mark_paid_msg, row.expense.description, Formatters.pkr(amount)))
                .setPositiveButton(R.string.btn_yes, (d, w) -> {
                    Payment p = new Payment();
                    p.memberId = AppSession.currentMemberId;
                    p.date = Formatters.today();
                    p.amountPaisa = amount;
                    p.linkedExpenseId = row.expense.id;
                    viewModel.addPayment(p, ok -> {
                        if (ok) Snackbar.make(fab, R.string.msg_marked_paid, Snackbar.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    public void markPaidFromSheet(long expenseId) {
        ExpenseListAdapter.Row r = rowsById.get(expenseId);
        if (r != null) onMarkPaid(r);
    }
}
