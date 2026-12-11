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
import com.example.creditcardexpensetracker.data.Member;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminMemberAdapter extends RecyclerView.Adapter<AdminMemberAdapter.Holder> {

    public interface Listener {
        void onRename(Member m);

        void onRemove(Member m);
    }

    private List<Member> members = new ArrayList<>();
    private Map<Long, String> balances = new HashMap<>();
    private Listener listener;

    public AdminMemberAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Member> list, Map<Long, String> balanceText) {
        members = list;
        balances = balanceText;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_member, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Member m = members.get(position);
        h.name.setText(m.name);
        h.badge.setVisibility(m.admin ? View.VISIBLE : View.GONE);
        String bal = balances.get(m.id);
        h.balance.setText(bal == null ? "" : bal);
        h.menu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.inflate(R.menu.menu_admin_member_item);
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_rename_member) {
                    listener.onRename(m);
                } else {
                    listener.onRemove(m);
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView name, badge, balance;
        ImageButton menu;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.tvAdminMemberName);
            badge = v.findViewById(R.id.tvAdminMemberBadge);
            balance = v.findViewById(R.id.tvAdminMemberBalance);
            menu = v.findViewById(R.id.btnAdminMemberMenu);
        }
    }
}
