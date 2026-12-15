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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.model.Notice;
import com.example.creditcardexpensetracker.ui.AddEditNoticeActivity;
import com.example.creditcardexpensetracker.ui.adapters.NoticeAdapter;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class NoticesFragment extends Fragment {

    NoticeAdapter adapter;
    TextView tvEmpty;
    EditText etSearch;
    List<Notice> allNotices = new ArrayList<>();
    ListenerRegistration registration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notices, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvEmpty = view.findViewById(R.id.tvNoticesEmpty);
        etSearch = view.findViewById(R.id.etSearchNotices);
        RecyclerView rv = view.findViewById(R.id.rvNotices);

        adapter = new NoticeAdapter(new NoticeAdapter.NoticeListener() {
            @Override
            public void onOpen(Notice notice) {
                Intent intent = new Intent(requireContext(), AddEditNoticeActivity.class);
                intent.putExtra(Extras.EXTRA_NOTICE_ID, notice.getId());
                intent.putExtra(Extras.EXTRA_NOTICE_TITLE, notice.getTitle());
                intent.putExtra(Extras.EXTRA_NOTICE_MESSAGE, notice.getMessage());
                startActivity(intent);
            }

            @Override
            public void onDelete(Notice notice) {
                confirmDelete(notice);
            }
        });
        rv.setAdapter(adapter);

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

        view.findViewById(R.id.fabAddNotice).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditNoticeActivity.class)));
    }

    @Override
    public void onStart() {
        super.onStart();
        registration = FirebaseHelper.notices()
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) {
                        if (isAdded()) Toast.makeText(requireContext(), R.string.msg_no_internet, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    List<Notice> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Notice n = doc.toObject(Notice.class);
                        if (n != null) {
                            n.setId(doc.getId());
                            list.add(n);
                        }
                    }
                    allNotices = list;
                    applyFilter();
                });
    }

    @Override
    public void onStop() {
        if (registration != null) registration.remove();
        super.onStop();
    }

    private void applyFilter() {
        if (!isAdded()) return;
        String query = etSearch.getText().toString().trim().toLowerCase();
        List<Notice> result = new ArrayList<>();
        for (Notice n : allNotices) {
            String text = (n.getTitle() + " " + n.getMessage()).toLowerCase();
            if (query.isEmpty() || text.contains(query)) result.add(n);
        }
        adapter.setNotices(result);
        tvEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete(Notice notice) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_notice_title)
                .setMessage(R.string.dialog_delete_notice_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (d, w) ->
                        FirebaseHelper.notices().document(notice.getId()).delete()
                                .addOnSuccessListener(x -> {
                                    FirebaseHelper.logActivity("Notice deleted: " + notice.getTitle());
                                    if (isAdded()) Toast.makeText(requireContext(), R.string.msg_notice_deleted, Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    if (isAdded()) Toast.makeText(requireContext(), getString(R.string.fmt_auth_failed, e.getMessage()), Toast.LENGTH_LONG).show();
                                }))
                .show();
    }
}
