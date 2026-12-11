package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.ui.adapters.MemberChoiceAdapter;
import com.example.creditcardexpensetracker.ui.viewmodel.MemberViewModel;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

public class WhoAreYouActivity extends AppCompatActivity {

    MemberChoiceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_who_are_you);
        UiUtils.fixInsets(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_admin) {
                openAdmin();
                return true;
            }
            return false;
        });

        RecyclerView rv = findViewById(R.id.rvMembers);
        adapter = new MemberChoiceAdapter(this::pickMember);
        rv.setAdapter(adapter);

        MemberViewModel viewModel = new ViewModelProvider(this).get(MemberViewModel.class);
        viewModel.getMembers().observe(this, members -> adapter.setMembers(members));
    }

    private void pickMember(Member m) {
        if (m.admin) {
            PinDialog.show(this, () -> {
                AppSession.adminUnlocked = true;
                goToTab(m);
            });
        } else {
            AppSession.adminUnlocked = false;
            goToTab(m);
        }
    }

    private void goToTab(Member m) {
        AppSession.setCurrentMember(this, m.id);
        startActivity(new Intent(this, MemberTabActivity.class));
        finish();
    }

    private void openAdmin() {
        if (AppSession.adminUnlocked) {
            startActivity(new Intent(this, AdminActivity.class));
            return;
        }
        PinDialog.show(this, () -> {
            AppSession.adminUnlocked = true;
            startActivity(new Intent(this, AdminActivity.class));
        });
    }
}
