package com.example.creditcardexpensetracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Member;

import java.util.ArrayList;
import java.util.List;

public class MemberChoiceAdapter extends RecyclerView.Adapter<MemberChoiceAdapter.Holder> {

    public interface OnMemberClick {
        void onClick(Member member);
    }

    private List<Member> members = new ArrayList<>();
    private OnMemberClick listener;

    public MemberChoiceAdapter(OnMemberClick listener) {
        this.listener = listener;
    }

    public void setMembers(List<Member> list) {
        members = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member_choice, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Member m = members.get(position);
        h.name.setText(m.name);
        h.initial.setText(m.name.substring(0, 1).toUpperCase());
        h.badge.setVisibility(m.admin ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> listener.onClick(m));
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView initial, name, badge;

        Holder(View v) {
            super(v);
            initial = v.findViewById(R.id.tvMemberInitial);
            name = v.findViewById(R.id.tvMemberName);
            badge = v.findViewById(R.id.tvMemberAdminBadge);
        }
    }
}
