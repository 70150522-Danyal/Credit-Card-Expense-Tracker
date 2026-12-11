package com.example.creditcardexpensetracker.ui;

import android.app.Application;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.data.AppRepository;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class PinDialog {

    public static void show(Context context, Runnable onSuccess) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_pin, null);
        TextInputLayout til = view.findViewById(R.id.tilPinEntry);
        TextInputEditText et = view.findViewById(R.id.etPinEntry);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.pin_dialog_title)
                .setView(view)
                .setPositiveButton(R.string.btn_unlock, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String pin = et.getText() == null ? "" : et.getText().toString();
            new AppRepository((Application) context.getApplicationContext()).checkPin(pin, ok -> {
                if (ok) {
                    dialog.dismiss();
                    onSuccess.run();
                } else {
                    til.setError(context.getString(R.string.err_wrong_pin));
                    et.setText("");
                }
            });
        }));
        dialog.show();
    }
}
