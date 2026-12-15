package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.ui.fragments.DashboardFragment;
import com.example.creditcardexpensetracker.ui.fragments.ExpensesFragment;
import com.example.creditcardexpensetracker.ui.fragments.NoticesFragment;
import com.example.creditcardexpensetracker.ui.fragments.ProfileFragment;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    MaterialToolbar toolbar;
    BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (FirebaseHelper.currentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_home);
        UiUtils.fixInsets(this);
        AppSession.load(this);

        String name = getIntent().getStringExtra(Extras.EXTRA_USER_NAME);
        if (name != null && !name.isEmpty()) {
            AppSession.setUserName(this, name);
        }

        toolbar = findViewById(R.id.toolbar);
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                show(new DashboardFragment(), R.string.app_name);
            } else if (id == R.id.nav_expenses) {
                show(new ExpensesFragment(), R.string.nav_expenses);
            } else if (id == R.id.nav_notices) {
                show(new NoticesFragment(), R.string.notices_title);
            } else if (id == R.id.nav_profile) {
                show(new ProfileFragment(), R.string.profile_title);
            }
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        toolbar.setTitle(titleFor(bottomNav.getSelectedItemId()));
    }

    private int titleFor(int id) {
        if (id == R.id.nav_expenses) return R.string.nav_expenses;
        if (id == R.id.nav_notices) return R.string.notices_title;
        if (id == R.id.nav_profile) return R.string.profile_title;
        return R.string.app_name;
    }

    private void show(Fragment fragment, int titleRes) {
        toolbar.setTitle(titleRes);
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
