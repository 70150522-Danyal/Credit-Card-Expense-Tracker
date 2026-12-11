package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.ui.adapters.MemberChoiceAdapter;
import com.example.creditcardexpensetracker.ui.sample.SampleData;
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setMembers(SampleData.activeMembers());
    }

    private void pickMember(Member m) {
        if (m.admin) {
            PinDialog.show(this, pin -> pin.equals(SampleData.pin), () -> {
                AppSession.adminUnlocked = true;
                goToTab(m);
            });
        } else {
            AppSession.adminUnlocked = false;
            goToTab(m);
        }
    }

    private void goToTab(Member m) {
        AppSession.currentMemberId = m.id;
        startActivity(new Intent(this, MemberTabActivity.class));
        finish();
    }

    private void openAdmin() {
        if (AppSession.adminUnlocked) {
            startActivity(new Intent(this, AdminActivity.class));
            return;
        }
        PinDialog.show(this, pin -> pin.equals(SampleData.pin), () -> {
            AppSession.adminUnlocked = true;
            startActivity(new Intent(this, AdminActivity.class));
        });
    }
}
