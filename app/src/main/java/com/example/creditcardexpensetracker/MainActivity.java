package com.example.creditcardexpensetracker;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creditcardexpensetracker.ui.MemberTabActivity;
import com.example.creditcardexpensetracker.ui.SetupActivity;
import com.example.creditcardexpensetracker.ui.WhoAreYouActivity;
import com.example.creditcardexpensetracker.ui.sample.SampleData;
import com.example.creditcardexpensetracker.util.AppSession;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent i;
        if (!SampleData.setupDone) {
            i = new Intent(this, SetupActivity.class);
        } else if (AppSession.currentMemberId != -1) {
            i = new Intent(this, MemberTabActivity.class);
        } else {
            i = new Intent(this, WhoAreYouActivity.class);
        }
        startActivity(i);
        finish();
    }
}
