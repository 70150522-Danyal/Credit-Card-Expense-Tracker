package com.example.creditcardexpensetracker.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.model.Notice;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseUser;

import java.util.HashMap;
import java.util.Map;

public class AddEditNoticeActivity extends AppCompatActivity {

    TextInputLayout tilTitle, tilMessage;
    TextInputEditText etTitle, etMessage;
    Button btnSave;
    String noticeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_notice);
        UiUtils.fixInsets(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        tilTitle = findViewById(R.id.tilNoticeTitle);
        tilMessage = findViewById(R.id.tilNoticeMessage);
        etTitle = findViewById(R.id.etNoticeTitle);
        etMessage = findViewById(R.id.etNoticeMessage);
        btnSave = findViewById(R.id.btnSaveNotice);

        noticeId = getIntent().getStringExtra(Extras.EXTRA_NOTICE_ID);
        if (noticeId != null) {
            toolbar.setTitle(R.string.edit_notice_title);
            etTitle.setText(getIntent().getStringExtra(Extras.EXTRA_NOTICE_TITLE));
            etMessage.setText(getIntent().getStringExtra(Extras.EXTRA_NOTICE_MESSAGE));
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
        String message = etMessage.getText() == null ? "" : etMessage.getText().toString().trim();
        tilTitle.setError(title.isEmpty() ? getString(R.string.err_required) : null);
        tilMessage.setError(message.isEmpty() ? getString(R.string.err_required) : null);
        if (title.isEmpty() || message.isEmpty()) return;

        btnSave.setEnabled(false);
        if (noticeId == null) {
            FirebaseUser user = FirebaseHelper.currentUser();
            String uid = user == null ? "" : user.getUid();
            Notice notice = new Notice(title, message, AppSession.userName, uid, System.currentTimeMillis());
            FirebaseHelper.notices().add(notice)
                    .addOnSuccessListener(ref -> {
                        FirebaseHelper.logActivity("Notice posted: " + title);
                        Toast.makeText(this, R.string.msg_notice_saved, Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(this::showError);
        } else {
            Map<String, Object> changes = new HashMap<>();
            changes.put("title", title);
            changes.put("message", message);
            FirebaseHelper.notices().document(noticeId).update(changes)
                    .addOnSuccessListener(x -> {
                        FirebaseHelper.logActivity("Notice edited: " + title);
                        Toast.makeText(this, R.string.msg_notice_updated, Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(this::showError);
        }
    }

    private void showError(Exception e) {
        btnSave.setEnabled(true);
        Toast.makeText(this, getString(R.string.fmt_auth_failed, e.getMessage()), Toast.LENGTH_LONG).show();
    }
}
