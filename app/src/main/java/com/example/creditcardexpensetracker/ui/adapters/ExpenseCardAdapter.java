package com.example.creditcardexpensetracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.util.Formatters;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseCardAdapter extends RecyclerView.Adapter<ExpenseCardAdapter.ExpenseViewHolder> {

    public interface OnExpenseClick {
        void onClick(Expense expense, String memberName);
    }

    private List<Expense> expenses = new ArrayList<>();
    private Map<Long, String> memberNames = new HashMap<>();
    private OnExpenseClick listener;

    public ExpenseCardAdapter(OnExpenseClick listener) {
        this.listener = listener;
    }

    public void setData(List<Expense> expenses, Map<Long, String> memberNames) {
        this.expenses = expenses;
        this.memberNames = memberNames;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense_card, parent, false);
        return new ExpenseViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense e = expenses.get(position);
        String name = memberNames.get(e.memberId);
        if (name == null) name = "";
        holder.tvDescription.setText(e.description);
        holder.tvMember.setText(name);
        holder.tvDate.setText(Formatters.date(e.date));
        holder.tvAmount.setText(Formatters.pkr(e.totalPaisa));
        holder.ivType.setImageResource(e.isForeign() ? R.drawable.ic_payments : R.drawable.ic_receipt);
        String finalName = name;
        holder.itemView.setOnClickListener(v -> listener.onClick(e, finalName));
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvDescription, tvMember, tvDate, tvAmount;
        ImageView ivType;

        ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescription = itemView.findViewById(R.id.tvCardDescription);
            tvMember = itemView.findViewById(R.id.tvCardMember);
            tvDate = itemView.findViewById(R.id.tvCardDate);
            tvAmount = itemView.findViewById(R.id.tvCardAmount);
            ivType = itemView.findViewById(R.id.ivExpenseType);
        }
    }
}
