package com.example.creditcardexpensetracker.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.creditcardexpensetracker.MainActivity;
import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.AppRepository;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.logic.DueDates;
import com.example.creditcardexpensetracker.model.ActivityLog;
import com.example.creditcardexpensetracker.ui.AdminActivity;
import com.example.creditcardexpensetracker.ui.PinDialog;
import com.example.creditcardexpensetracker.ui.viewmodel.MemberViewModel;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.example.creditcardexpensetracker.util.Formatters;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    public static final String CARD_IMAGE_URL = "https://images.unsplash.com/photo-1613243555988-441166d4d6fd?w=1080&q=80";

    TextView tvHello, tvCardName, tvTotal, tvCount, tvMembers, tvReminder, tvActivityEmpty;
    LinearLayout layoutActivity;
    MemberViewModel viewModel;
    Query activityQuery;
    ValueEventListener activityListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvHello = view.findViewById(R.id.tvHello);
        tvCardName = view.findViewById(R.id.tvCardName);
        tvTotal = view.findViewById(R.id.tvTotalSpent);
        tvCount = view.findViewById(R.id.tvExpenseCount);
        tvMembers = view.findViewById(R.id.tvMemberCount);
        tvReminder = view.findViewById(R.id.tvDueReminder);
        tvActivityEmpty = view.findViewById(R.id.tvActivityEmpty);
        layoutActivity = view.findViewById(R.id.layoutActivity);
        ImageView banner = view.findViewById(R.id.ivCardBanner);

        Glide.with(this)
                .load(CARD_IMAGE_URL)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .centerCrop()
                .into(banner);

        viewModel = new ViewModelProvider(requireActivity()).get(MemberViewModel.class);
        viewModel.getExpenses().observe(getViewLifecycleOwner(), this::showTotals);
        viewModel.getMembers().observe(getViewLifecycleOwner(), members -> tvMembers.setText(String.valueOf(members.size())));

        view.findViewById(R.id.btnOpenTabs).setOnClickListener(v -> startActivity(new Intent(requireContext(), MainActivity.class)));
        view.findViewById(R.id.btnOpenAdmin).setOnClickListener(v -> openAdmin());

        activityQuery = FirebaseHelper.activity().orderByChild("time").limitToLast(8);
        activityListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<ActivityLog> logs = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    ActivityLog log = child.getValue(ActivityLog.class);
                    if (log != null) logs.add(log);
                }
                Collections.reverse(logs);
                showActivity(logs);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tvActivityEmpty.setVisibility(View.VISIBLE);
            }
        };
    }

    @Override
    public void onResume() {
        super.onResume();
        String name = AppSession.userName == null || AppSession.userName.isEmpty() ? "there" : AppSession.userName;
        tvHello.setText(getString(R.string.fmt_hello, name));

        boolean reminder = AppSession.getBool(requireContext(), AppSession.KEY_DUE_REMINDER, true);
        if (reminder) {
            String next = Formatters.date(DueDates.upcomingNinth(LocalDate.now()).toString());
            tvReminder.setText(getString(R.string.fmt_due_reminder, next));
            tvReminder.setVisibility(View.VISIBLE);
        } else {
            tvReminder.setVisibility(View.GONE);
        }

        viewModel.getSettings(settings -> {
            if (!isAdded()) return;
            String card = settings.get(AppRepository.CARD_NAME);
            tvCardName.setText(card == null ? getString(R.string.card_not_set) : card);
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        activityQuery.addValueEventListener(activityListener);
    }

    @Override
    public void onStop() {
        activityQuery.removeEventListener(activityListener);
        super.onStop();
    }

    private void showTotals(List<Expense> expenses) {
        long total = 0;
        for (Expense e : expenses) total += e.totalPaisa;
        tvTotal.setText(Formatters.pkr(total));
        tvCount.setText(String.valueOf(expenses.size()));
    }

    private void showActivity(List<ActivityLog> logs) {
        if (!isAdded()) return;
        layoutActivity.removeAllViews();
        tvActivityEmpty.setVisibility(logs.isEmpty() ? View.VISIBLE : View.GONE);
        SimpleDateFormat format = new SimpleDateFormat("d MMM, h:mm a", Locale.US);
        for (ActivityLog log : logs) {
            TextView tv = new TextView(requireContext());
            tv.setText("\u2022 " + log.getText() + "  (" + format.format(new Date(log.getTime())) + ")");
            tv.setPadding(0, 8, 0, 8);
            layoutActivity.addView(tv);
        }
    }

    private void openAdmin() {
        new AppRepository(requireActivity().getApplication()).isSetupDone(done -> {
            if (!done) {
                startActivity(new Intent(requireContext(), MainActivity.class));
                return;
            }
            if (AppSession.adminUnlocked) {
                startActivity(new Intent(requireContext(), AdminActivity.class));
                return;
            }
            PinDialog.show(requireContext(), () -> {
                AppSession.adminUnlocked = true;
                startActivity(new Intent(requireContext(), AdminActivity.class));
            });
        });
    }
}
