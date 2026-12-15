package com.example.creditcardexpensetracker.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.ui.AddEditExpenseActivity;
import com.example.creditcardexpensetracker.ui.ExpenseDetailActivity;
import com.example.creditcardexpensetracker.ui.PinDialog;
import com.example.creditcardexpensetracker.ui.adapters.ExpenseCardAdapter;
import com.example.creditcardexpensetracker.ui.viewmodel.MemberViewModel;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpensesFragment extends Fragment {

    ExpenseCardAdapter adapter;
    TextView tvEmpty;
    EditText etSearch;
    ChipGroup chipGroup;
    List<Expense> allExpenses = new ArrayList<>();
    Map<Long, String> memberNames = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expenses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvEmpty = view.findViewById(R.id.tvExpensesEmpty);
        etSearch = view.findViewById(R.id.etSearchExpenses);
        chipGroup = view.findViewById(R.id.chipGroupSort);
        RecyclerView rv = view.findViewById(R.id.rvExpenses);

        adapter = new ExpenseCardAdapter((expense, memberName) -> {
            Intent intent = new Intent(requireContext(), ExpenseDetailActivity.class);
            intent.putExtra(Extras.EXTRA_EXPENSE_ID, expense.id);
            intent.putExtra(Extras.EXTRA_MEMBER_NAME, memberName);
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        MemberViewModel viewModel = new ViewModelProvider(requireActivity()).get(MemberViewModel.class);
        viewModel.getMembers().observe(getViewLifecycleOwner(), members -> {
            memberNames.clear();
            for (Member m : members) memberNames.put(m.id, m.name);
            applyFilter();
        });
        viewModel.getExpenses().observe(getViewLifecycleOwner(), expenses -> {
            allExpenses = expenses;
            applyFilter();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        chipGroup.setOnCheckedStateChangeListener((group, ids) -> applyFilter());

        view.findViewById(R.id.fabAddExpense).setOnClickListener(v -> {
            if (AppSession.adminUnlocked) {
                startActivity(new Intent(requireContext(), AddEditExpenseActivity.class));
            } else {
                PinDialog.show(requireContext(), () -> {
                    AppSession.adminUnlocked = true;
                    startActivity(new Intent(requireContext(), AddEditExpenseActivity.class));
                });
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        applyFilter();
    }

    private void applyFilter() {
        if (adapter == null) return;
        String query = etSearch.getText().toString().trim().toLowerCase();
        List<Expense> result = new ArrayList<>();
        for (Expense e : allExpenses) {
            String member = memberNames.get(e.memberId);
            String text = (e.description + " " + (member == null ? "" : member)).toLowerCase();
            if (query.isEmpty() || text.contains(query)) result.add(e);
        }
        int checked = chipGroup.getCheckedChipId();
        if (checked == R.id.chipOldest) {
            result.sort((a, b) -> a.date.compareTo(b.date));
        } else if (checked == R.id.chipAmount) {
            result.sort((a, b) -> Long.compare(b.totalPaisa, a.totalPaisa));
        } else {
            result.sort((a, b) -> b.date.compareTo(a.date));
        }
        adapter.setData(result, new HashMap<>(memberNames));
        tvEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
