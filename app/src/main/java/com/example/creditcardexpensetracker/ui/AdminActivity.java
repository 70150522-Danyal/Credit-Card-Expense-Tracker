package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.ui.adapters.AdminExpenseAdapter;
import com.example.creditcardexpensetracker.ui.adapters.AdminMemberAdapter;
import com.example.creditcardexpensetracker.ui.sample.SampleData;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.Formatters;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminActivity extends AppCompatActivity implements AdminExpenseAdapter.Listener, AdminMemberAdapter.Listener {

    View pageExpenses, pageMembers, pageSettings;
    ExtendedFloatingActionButton fab;
    MaterialAutoCompleteTextView actvFilter;
    TextInputEditText etSearch, etCardName, etFtf, etFed, etAdv, etIt;
    TextInputLayout tilFtf, tilFed, tilAdv, tilIt, tilCardName;
    TextView tvExpensesEmpty;

    AdminExpenseAdapter expenseAdapter;
    AdminMemberAdapter memberAdapter;

    int currentTab = 0;
    long filterMemberId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        UiUtils.fixInsets(this);

        if (!AppSession.adminUnlocked) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_lock_admin) {
                AppSession.adminUnlocked = false;
                finish();
                return true;
            }
            return false;
        });

        pageExpenses = findViewById(R.id.includeAdminExpenses);
        pageMembers = findViewById(R.id.includeAdminMembers);
        pageSettings = findViewById(R.id.includeAdminSettings);
        fab = findViewById(R.id.fabAdmin);
        actvFilter = findViewById(R.id.actvFilterMember);
        etSearch = findViewById(R.id.etSearch);
        tvExpensesEmpty = findViewById(R.id.tvAdminExpensesEmpty);
        tilCardName = findViewById(R.id.tilSettingsCardName);
        etCardName = findViewById(R.id.etSettingsCardName);
        tilFtf = findViewById(R.id.tilFtfPct);
        tilFed = findViewById(R.id.tilFedPct);
        tilAdv = findViewById(R.id.tilAdvTaxPct);
        tilIt = findViewById(R.id.tilItTaxPct);
        etFtf = findViewById(R.id.etFtfPct);
        etFed = findViewById(R.id.etFedPct);
        etAdv = findViewById(R.id.etAdvTaxPct);
        etIt = findViewById(R.id.etItTaxPct);

        RecyclerView rvExpenses = findViewById(R.id.rvAdminExpenses);
        expenseAdapter = new AdminExpenseAdapter(this);
        rvExpenses.setAdapter(expenseAdapter);

        RecyclerView rvMembers = findViewById(R.id.rvAdminMembers);
        memberAdapter = new AdminMemberAdapter(this);
        rvMembers.setAdapter(memberAdapter);

        TabLayout tabs = findViewById(R.id.tabLayoutAdmin);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                showTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        fab.setOnClickListener(v -> {
            if (currentTab == 0) {
                startActivity(new Intent(this, AddEditExpenseActivity.class));
            } else if (currentTab == 1) {
                memberNameDialog(null);
            }
        });

        actvFilter.setOnItemClickListener((parent, view, position, id) -> {
            List<Member> members = SampleData.activeMembers();
            filterMemberId = position == 0 ? -1 : members.get(position - 1).id;
            loadExpenses();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadExpenses();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        Button btnSave = findViewById(R.id.btnSaveSettings);
        btnSave.setOnClickListener(v -> saveSettings());
        findViewById(R.id.btnChangePin).setOnClickListener(v -> changePinDialog());

        etCardName.setText(SampleData.cardName);
        etFtf.setText(SampleData.ftfPct);
        etFed.setText(SampleData.fedPct);
        etAdv.setText(SampleData.advTaxPct);
        etIt.setText(SampleData.itTaxPct);

        showTab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AppSession.adminUnlocked) return;
        setupFilter();
        loadExpenses();
        loadMembers();
    }

    private void showTab() {
        pageExpenses.setVisibility(currentTab == 0 ? View.VISIBLE : View.GONE);
        pageMembers.setVisibility(currentTab == 1 ? View.VISIBLE : View.GONE);
        pageSettings.setVisibility(currentTab == 2 ? View.VISIBLE : View.GONE);
        if (currentTab == 2) {
            fab.hide();
        } else {
            fab.setText(currentTab == 0 ? R.string.btn_add_expense : R.string.btn_add_member);
            fab.show();
        }
    }

    private void setupFilter() {
        List<String> names = new ArrayList<>();
        names.add(getString(R.string.filter_all_members));
        for (Member m : SampleData.activeMembers()) names.add(m.name);
        actvFilter.setSimpleItems(names.toArray(new String[0]));
        if (filterMemberId == -1) actvFilter.setText(names.get(0), false);
    }

    private void loadExpenses() {
        String q = etSearch.getText() == null ? "" : etSearch.getText().toString().trim().toLowerCase();
        List<Expense> list = new ArrayList<>();
        for (Expense e : SampleData.expenses) {
            if (filterMemberId != -1 && e.memberId != filterMemberId) continue;
            if (!q.isEmpty() && !e.description.toLowerCase().contains(q)) continue;
            list.add(e);
        }
        Map<Long, String> names = new HashMap<>();
        for (Member m : SampleData.members) names.put(m.id, m.name);
        expenseAdapter.setData(list, names);
        tvExpensesEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadMembers() {
        List<Member> members = SampleData.activeMembers();
        Map<Long, String> bal = new HashMap<>();
        for (Member m : members) {
            bal.put(m.id, getString(R.string.fmt_outstanding, Formatters.pkr(SampleData.summaryFor(m.id)[2])));
        }
        memberAdapter.setData(members, bal);
    }

    @Override
    public void onEdit(Expense e) {
        Intent i = new Intent(this, AddEditExpenseActivity.class);
        i.putExtra(Extras.EXTRA_EXPENSE_ID, e.id);
        startActivity(i);
    }

    @Override
    public void onDelete(Expense e) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_expense_title)
                .setMessage(R.string.dialog_delete_expense_msg)
                .setPositiveButton(R.string.btn_delete, (d, w) -> {
                    SampleData.expenses.remove(e);
                    loadExpenses();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public void onRename(Member m) {
        memberNameDialog(m);
    }

    @Override
    public void onRemove(Member m) {
        if (m.admin) {
            Toast.makeText(this, R.string.msg_cant_remove_admin, Toast.LENGTH_SHORT).show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_remove_member_title)
                .setMessage(getString(R.string.fmt_remove_member_msg, m.name))
                .setPositiveButton(R.string.action_remove, (d, w) -> {
                    m.active = false;
                    loadMembers();
                    setupFilter();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void memberNameDialog(Member editing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_member_name, null);
        TextInputLayout til = view.findViewById(R.id.tilMemberName);
        TextInputEditText et = view.findViewById(R.id.etMemberName);
        if (editing != null) et.setText(editing.name);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(editing == null ? R.string.dialog_add_member_title : R.string.dialog_rename_member_title)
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
            for (Member m : SampleData.activeMembers()) {
                if (m.name.equalsIgnoreCase(name) && m != editing) {
                    til.setError(getString(R.string.err_member_exists));
                    return;
                }
            }
            if (editing == null) {
                SampleData.members.add(new Member(SampleData.nextId(), name, false));
            } else {
                editing.name = name;
            }
            dialog.dismiss();
            loadMembers();
            setupFilter();
            loadExpenses();
        }));
        dialog.show();
    }

    private boolean checkNumber(TextInputLayout til, TextInputEditText et) {
        til.setError(null);
        try {
            double d = Double.parseDouble(et.getText().toString());
            if (d < 0) throw new NumberFormatException();
            return true;
        } catch (NumberFormatException e) {
            til.setError(getString(R.string.err_number));
            return false;
        }
    }

    private void saveSettings() {
        tilCardName.setError(null);
        boolean ok = true;
        if (etCardName.getText().toString().trim().isEmpty()) {
            tilCardName.setError(getString(R.string.err_required));
            ok = false;
        }
        ok &= checkNumber(tilFtf, etFtf);
        ok &= checkNumber(tilFed, etFed);
        ok &= checkNumber(tilAdv, etAdv);
        ok &= checkNumber(tilIt, etIt);
        if (!ok) return;
        Toast.makeText(this, R.string.msg_settings_saved, Toast.LENGTH_SHORT).show();
    }

    private void changePinDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_change_pin, null);
        TextInputLayout tilCur = view.findViewById(R.id.tilCurrentPin);
        TextInputLayout tilNew = view.findViewById(R.id.tilNewPin);
        TextInputLayout tilConfirm = view.findViewById(R.id.tilConfirmNewPin);
        TextInputEditText etCur = view.findViewById(R.id.etCurrentPin);
        TextInputEditText etNew = view.findViewById(R.id.etNewPin);
        TextInputEditText etConfirm = view.findViewById(R.id.etConfirmNewPin);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_change_pin_title)
                .setView(view)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilCur.setError(null);
            tilNew.setError(null);
            tilConfirm.setError(null);
            String cur = etCur.getText().toString();
            String newPin = etNew.getText().toString();
            if (!cur.equals(SampleData.pin)) {
                tilCur.setError(getString(R.string.err_wrong_pin));
                return;
            }
            if (newPin.length() < 4 || newPin.length() > 6) {
                tilNew.setError(getString(R.string.err_pin_length));
                return;
            }
            if (!newPin.equals(etConfirm.getText().toString())) {
                tilConfirm.setError(getString(R.string.err_pin_match));
                return;
            }
            dialog.dismiss();
            Toast.makeText(this, R.string.msg_pin_changed, Toast.LENGTH_SHORT).show();
        }));
        dialog.show();
    }
}
