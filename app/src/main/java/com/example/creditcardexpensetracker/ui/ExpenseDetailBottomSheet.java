package com.example.creditcardexpensetracker.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.ui.adapters.ExpenseListAdapter;
import com.example.creditcardexpensetracker.ui.sample.SampleData;
import com.example.creditcardexpensetracker.util.Formatters;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;

public class ExpenseDetailBottomSheet extends BottomSheetDialogFragment {

    public static ExpenseDetailBottomSheet newInstance(long expenseId, long paid, int status, boolean canMarkPaid) {
        ExpenseDetailBottomSheet f = new ExpenseDetailBottomSheet();
        Bundle b = new Bundle();
        b.putLong("id", expenseId);
        b.putLong("paid", paid);
        b.putInt("status", status);
        b.putBoolean("canMark", canMarkPaid);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_expense_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        Bundle args = requireArguments();
        long id = args.getLong("id");
        long paid = args.getLong("paid");
        Expense e = SampleData.getExpense(id);
        if (e == null) {
            dismiss();
            return;
        }

        ((TextView) v.findViewById(R.id.tvDetailDescription)).setText(e.description);
        ExpenseListAdapter.setStatusChip(v.findViewById(R.id.chipDetailStatus), args.getInt("status"));
        ((TextView) v.findViewById(R.id.tvDetailDate)).setText(Formatters.date(e.date));
        ((TextView) v.findViewById(R.id.tvDetailDueDate)).setText(Formatters.date(e.dueDate));

        View foreign = v.findViewById(R.id.layoutDetailForeign);
        if (e.isForeign()) {
            foreign.setVisibility(View.VISIBLE);
            ((TextView) v.findViewById(R.id.tvDetailForeign)).setText(getString(R.string.fmt_foreign, e.currency, e.amountForeign, e.fxRate));
            ((TextView) v.findViewById(R.id.tvDetailBase)).setText(Formatters.pkr(e.basePaisa));
            ((TextView) v.findViewById(R.id.tvDetailFtf)).setText(Formatters.pkr(e.ftfPaisa));
            ((TextView) v.findViewById(R.id.tvDetailFed)).setText(Formatters.pkr(e.fedPaisa));
            ((TextView) v.findViewById(R.id.tvDetailAdvTax)).setText(Formatters.pkr(e.advTaxPaisa));
            ((TextView) v.findViewById(R.id.tvDetailItTax)).setText(Formatters.pkr(e.itTaxPaisa));
        } else {
            foreign.setVisibility(View.GONE);
        }
        ((TextView) v.findViewById(R.id.tvDetailTotal)).setText(Formatters.pkr(e.totalPaisa));
        ((TextView) v.findViewById(R.id.tvDetailPaid)).setText(Formatters.pkr(paid));
        ((TextView) v.findViewById(R.id.tvDetailRemaining)).setText(Formatters.pkr(Math.max(0, e.totalPaisa - paid)));

        Button mark = v.findViewById(R.id.btnDetailMarkPaid);
        mark.setVisibility(args.getBoolean("canMark") ? View.VISIBLE : View.GONE);
        mark.setOnClickListener(b -> {
            MemberTabActivity act = (MemberTabActivity) getActivity();
            dismiss();
            if (act != null) act.markPaidFromSheet(id);
        });
    }
}
