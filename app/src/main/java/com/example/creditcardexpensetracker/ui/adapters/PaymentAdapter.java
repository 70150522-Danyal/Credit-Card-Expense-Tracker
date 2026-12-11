package com.example.creditcardexpensetracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Payment;
import com.example.creditcardexpensetracker.util.Formatters;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.Holder> {

    public interface OnReceiptClick {
        void onReceipt(Payment payment);
    }

    private List<Payment> payments = new ArrayList<>();
    private Map<Long, String> expenseNames = new HashMap<>();
    private OnReceiptClick listener;

    public PaymentAdapter(OnReceiptClick listener) {
        this.listener = listener;
    }

    public void setPayments(List<Payment> list, Map<Long, String> names) {
        payments = list;
        expenseNames = names;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Payment p = payments.get(position);
        h.amount.setText(Formatters.pkr(p.amountPaisa));
        h.date.setText(Formatters.date(p.date));
        if (p.linkedExpenseId == null) {
            h.link.setText(R.string.payment_pool);
        } else {
            String name = expenseNames.get(p.linkedExpenseId);
            h.link.setText(h.itemView.getContext().getString(R.string.fmt_payment_for, name == null ? "?" : name));
        }
        if (p.note == null || p.note.isEmpty()) {
            h.note.setVisibility(View.GONE);
        } else {
            h.note.setVisibility(View.VISIBLE);
            h.note.setText(p.note);
        }
        if (p.receiptPath != null) {
            h.receipt.setVisibility(View.VISIBLE);
            h.receipt.setOnClickListener(v -> listener.onReceipt(p));
        } else {
            h.receipt.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return payments.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView amount, date, link, note;
        Button receipt;

        Holder(View v) {
            super(v);
            amount = v.findViewById(R.id.tvPaymentAmount);
            date = v.findViewById(R.id.tvPaymentDate);
            link = v.findViewById(R.id.tvPaymentLink);
            note = v.findViewById(R.id.tvPaymentNote);
            receipt = v.findViewById(R.id.btnViewReceipt);
        }
    }
}
