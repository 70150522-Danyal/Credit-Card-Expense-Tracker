package com.example.creditcardexpensetracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.model.Notice;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {

    public interface NoticeListener {
        void onOpen(Notice notice);

        void onDelete(Notice notice);
    }

    private List<Notice> notices = new ArrayList<>();
    private NoticeListener listener;
    private SimpleDateFormat format = new SimpleDateFormat("d MMM yyyy, h:mm a", Locale.US);

    public NoticeAdapter(NoticeListener listener) {
        this.listener = listener;
    }

    public void setNotices(List<Notice> notices) {
        this.notices = notices;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        Notice n = notices.get(position);
        holder.tvTitle.setText(n.getTitle());
        holder.tvMessage.setText(n.getMessage());
        String by = holder.itemView.getContext().getString(R.string.fmt_notice_by, n.getAuthorName());
        holder.tvMeta.setText(by + ", " + format.format(new Date(n.getCreatedAt())));
        holder.itemView.setOnClickListener(v -> listener.onOpen(n));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(n));
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    static class NoticeViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvMeta;
        ImageButton btnDelete;

        NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoticeTitle);
            tvMessage = itemView.findViewById(R.id.tvNoticeMessage);
            tvMeta = itemView.findViewById(R.id.tvNoticeMeta);
            btnDelete = itemView.findViewById(R.id.btnNoticeDelete);
        }
    }
}
