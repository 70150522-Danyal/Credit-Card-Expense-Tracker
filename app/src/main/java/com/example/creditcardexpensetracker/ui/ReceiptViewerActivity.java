package com.example.creditcardexpensetracker.ui;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.util.Extras;
import com.example.creditcardexpensetracker.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

public class ReceiptViewerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt_viewer);
        UiUtils.fixInsets(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ImageView iv = findViewById(R.id.ivReceiptFull);
        String path = getIntent().getStringExtra(Extras.EXTRA_RECEIPT_PATH);
        if (path != null) {
            if (path.startsWith("/")) {
                iv.setImageURI(Uri.fromFile(new File(path)));
            } else {
                iv.setImageURI(Uri.parse(path));
            }
        }
    }
}
