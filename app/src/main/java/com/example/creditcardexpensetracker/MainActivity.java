package com.example.creditcardexpensetracker;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creditcardexpensetracker.data.AppRepository;
import com.example.creditcardexpensetracker.ui.MemberTabActivity;
import com.example.creditcardexpensetracker.ui.SetupActivity;
import com.example.creditcardexpensetracker.ui.WhoAreYouActivity;
import com.example.creditcardexpensetracker.util.AppSession;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppSession.load(this);
        AppRepository repo = new AppRepository(getApplication());
        repo.isSetupDone(done -> {
            if (!done) {
                open(SetupActivity.class);
                return;
            }
            repo.getMember(AppSession.currentMemberId, m -> {
                if (m != null && m.active && !m.admin) {
                    open(MemberTabActivity.class);
                } else {
                    AppSession.logout(this);
                    open(WhoAreYouActivity.class);
                }
            });
        });
    }

    private void open(Class<?> c) {
        startActivity(new Intent(this, c));
        finish();
    }
}
