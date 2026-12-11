package com.example.creditcardexpensetracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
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

public class AdminExpenseAdapter extends RecyclerView.Adapter<AdminExpenseAdapter.Holder> {

    public interface Listener {
        void onEdit(Expense e);

        void onDelete(Expense e);
    }

    private List<Expense> expenses = new ArrayList<>();
    private Map<Long, String> memberNames = new HashMap<>();
    private Listener listener;

    public AdminExpenseAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Expense> list, Map<Long, String> names) {
        expenses = list;
        memberNames = names;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_expense, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Expense e = expenses.get(position);
        h.desc.setText(e.description);
        h.member.setText(memberNames.get(e.memberId));
        h.date.setText(Formatters.date(e.date));
        h.due.setText(h.itemView.getContext().getString(R.string.fmt_due_header, Formatters.date(e.dueDate)));
        h.amount.setText(Formatters.pkr(e.totalPaisa));
        h.itemView.setOnClickListener(v -> listener.onEdit(e));
        h.menu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.inflate(R.menu.menu_admin_expense_item);
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_edit_expense) {
                    listener.onEdit(e);
                } else if (item.getItemId() == R.id.action_delete_expense) {
                    listener.onDelete(e);
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView desc, member, date, due, amount;
        ImageButton menu;

        Holder(View v) {
            super(v);
            desc = v.findViewById(R.id.tvAdminExpDescription);
            member = v.findViewById(R.id.tvAdminExpMember);
            date = v.findViewById(R.id.tvAdminExpDate);
            due = v.findViewById(R.id.tvAdminExpDue);
            amount = v.findViewById(R.id.tvAdminExpAmount);
            menu = v.findViewById(R.id.btnAdminExpMenu);
        }
    }
}
