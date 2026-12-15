package com.example.creditcardexpensetracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean dark = AppSession.getBool(this, AppSession.KEY_DARK_MODE, false);
        AppCompatDelegate.setDefaultNightMode(dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        UiUtils.fixInsets(this);
        AppSession.load(this);

        ImageView logo = findViewById(R.id.ivSplashLogo);
        TextView name = findViewById(R.id.tvSplashName);
        TextView tagline = findViewById(R.id.tvSplashTagline);
        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.splash_logo);
        Animation textAnim = AnimationUtils.loadAnimation(this, R.anim.splash_text);
        logo.startAnimation(logoAnim);
        name.startAnimation(textAnim);
        tagline.startAnimation(textAnim);

        handler.postDelayed(this::goNext, 2200);
    }

    private void goNext() {
        FirebaseUser user = FirebaseHelper.currentUser();
        Intent intent;
        if (user != null) {
            intent = new Intent(this, HomeActivity.class);
            intent.putExtra(Extras.EXTRA_USER_NAME, AppSession.userName);
        } else {
            intent = new Intent(this, LoginActivity.class);
        }
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
