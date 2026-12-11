package com.example.creditcardexpensetracker.ui.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.logic.FifoResult;
import com.example.creditcardexpensetracker.util.Formatters;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class ExpenseListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int PAID = FifoResult.PAID;
    public static final int PARTIAL = FifoResult.PARTIAL;
    public static final int UNPAID = FifoResult.UNPAID;

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ROW = 1;

    public static class Row {
        public Expense expense;
        public long paid;
        public int status;

        public Row(Expense expense, long paid, int status) {
            this.expense = expense;
            this.paid = paid;
            this.status = status;
        }

        public long remaining() {
            return expense.totalPaisa - paid;
        }
    }

    static class Header {
        String dueDate;
        long total;
    }

    public interface Listener {
        void onExpenseClick(Row row);

        void onMarkPaid(Row row);
    }

    private List<Object> items = new ArrayList<>();
    private boolean readOnly;
    private Listener listener;

    public ExpenseListAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setRows(List<Row> rows, boolean readOnly) {
        this.readOnly = readOnly;
        items.clear();
        Header current = null;
        for (Row r : rows) {
            if (current == null || !current.dueDate.equals(r.expense.dueDate)) {
                current = new Header();
                current.dueDate = r.expense.dueDate;
                items.add(current);
            }
            current.total += r.expense.totalPaisa;
            items.add(r);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof Header ? TYPE_HEADER : TYPE_ROW;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(inf.inflate(R.layout.item_due_header, parent, false));
        }
        return new RowHolder(inf.inflate(R.layout.item_expense, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = items.get(position);
        if (holder instanceof HeaderHolder) {
            Header hd = (Header) item;
            HeaderHolder h = (HeaderHolder) holder;
            h.title.setText(h.itemView.getContext().getString(R.string.fmt_due_header, Formatters.date(hd.dueDate)));
            h.total.setText(Formatters.pkr(hd.total));
            return;
        }
        Row r = (Row) item;
        RowHolder h = (RowHolder) holder;
        Expense e = r.expense;
        h.desc.setText(e.description);
        h.amount.setText(Formatters.pkr(e.totalPaisa));
        h.date.setText(Formatters.date(e.date));
        if (e.isForeign()) {
            h.foreign.setVisibility(View.VISIBLE);
            h.foreign.setText(h.itemView.getContext().getString(R.string.fmt_foreign, e.currency, e.amountForeign, e.fxRate));
        } else {
            h.foreign.setVisibility(View.GONE);
        }
        setStatusChip(h.status, r.status);
        h.markPaid.setVisibility(!readOnly && r.status != PAID ? View.VISIBLE : View.GONE);
        h.markPaid.setOnClickListener(v -> listener.onMarkPaid(r));
        h.itemView.setOnClickListener(v -> listener.onExpenseClick(r));
    }

    public static void setStatusChip(Chip chip, int status) {
        int text, color;
        if (status == PAID) {
            text = R.string.status_paid;
            color = R.color.status_paid;
        } else if (status == PARTIAL) {
            text = R.string.status_partial;
            color = R.color.status_partial;
        } else {
            text = R.string.status_unpaid;
            color = R.color.status_unpaid;
        }
        chip.setText(text);
        int c = ContextCompat.getColor(chip.getContext(), color);
        chip.setTextColor(c);
        chip.setChipStrokeColor(ColorStateList.valueOf(c));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        TextView title, total;

        HeaderHolder(View v) {
            super(v);
            title = v.findViewById(R.id.tvDueHeader);
            total = v.findViewById(R.id.tvDueHeaderTotal);
        }
    }

    static class RowHolder extends RecyclerView.ViewHolder {
        TextView desc, amount, date, foreign;
        Chip status;
        Button markPaid;

        RowHolder(View v) {
            super(v);
            desc = v.findViewById(R.id.tvExpenseDescription);
            amount = v.findViewById(R.id.tvExpenseAmount);
            date = v.findViewById(R.id.tvExpenseDate);
            foreign = v.findViewById(R.id.tvExpenseForeign);
            status = v.findViewById(R.id.chipExpenseStatus);
            markPaid = v.findViewById(R.id.btnMarkPaid);
        }
    }
}
