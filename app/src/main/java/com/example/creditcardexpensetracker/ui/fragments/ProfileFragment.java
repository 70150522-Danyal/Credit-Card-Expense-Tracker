package com.example.creditcardexpensetracker.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.creditcardexpensetracker.R;
import com.example.creditcardexpensetracker.model.UserProfile;
import com.example.creditcardexpensetracker.ui.LoginActivity;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.FirebaseHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    TextView tvName, tvEmail, tvPhone;
    ImageView ivAvatar;
    UserProfile profile;
    ListenerRegistration registration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvPhone = view.findViewById(R.id.tvProfilePhone);
        ivAvatar = view.findViewById(R.id.ivAvatar);

        MaterialSwitch switchDark = view.findViewById(R.id.switchDarkMode);
        MaterialSwitch switchReminder = view.findViewById(R.id.switchDueReminder);
        switchDark.setChecked(AppSession.getBool(requireContext(), AppSession.KEY_DARK_MODE, false));
        switchReminder.setChecked(AppSession.getBool(requireContext(), AppSession.KEY_DUE_REMINDER, true));
        switchDark.setOnCheckedChangeListener((b, checked) -> {
            AppSession.putBool(requireContext(), AppSession.KEY_DARK_MODE, checked);
            AppCompatDelegate.setDefaultNightMode(checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });
        switchReminder.setOnCheckedChangeListener((b, checked) ->
                AppSession.putBool(requireContext(), AppSession.KEY_DUE_REMINDER, checked));

        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditDialog());
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
        view.findViewById(R.id.btnDeleteAccount).setOnClickListener(v -> confirmDeleteAccount());
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser user = FirebaseHelper.currentUser();
        if (user == null) return;
        tvEmail.setText(user.getEmail());
        registration = FirebaseHelper.users().document(user.getUid())
                .addSnapshotListener((doc, error) -> {
                    if (error != null || doc == null || !isAdded()) return;
                    profile = doc.toObject(UserProfile.class);
                    if (profile == null) return;
                    tvName.setText(profile.getName());
                    tvPhone.setText(profile.getPhone());
                    AppSession.setUserName(requireContext(), profile.getName());
                    loadAvatar(profile.getName());
                });
    }

    @Override
    public void onStop() {
        if (registration != null) registration.remove();
        super.onStop();
    }

    private void loadAvatar(String name) {
        String encoded;
        try {
            encoded = URLEncoder.encode(name, "UTF-8");
        } catch (Exception e) {
            encoded = "User";
        }
        String url = "https://ui-avatars.com/api/?size=256&rounded=true&background=1F4E79&color=ffffff&name=" + encoded;
        Glide.with(this).load(url).placeholder(R.drawable.ic_person).error(R.drawable.ic_person).into(ivAvatar);
    }

    private void showEditDialog() {
        if (profile == null) return;
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null);
        TextInputLayout tilName = dialogView.findViewById(R.id.tilEditName);
        TextInputLayout tilPhone = dialogView.findViewById(R.id.tilEditPhone);
        TextInputEditText etName = dialogView.findViewById(R.id.etEditName);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etEditPhone);
        etName.setText(profile.getName());
        etPhone.setText(profile.getPhone());

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_edit_profile_title)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String phone = etPhone.getText() == null ? "" : etPhone.getText().toString().trim();
            tilName.setError(name.isEmpty() ? getString(R.string.err_required) : null);
            tilPhone.setError(phone.matches("[0-9+]{10,13}") ? null : getString(R.string.err_phone));
            if (name.isEmpty() || !phone.matches("[0-9+]{10,13}")) return;

            Map<String, Object> changes = new HashMap<>();
            changes.put("name", name);
            changes.put("phone", phone);
            FirebaseHelper.users().document(profile.getUid()).update(changes)
                    .addOnSuccessListener(x -> {
                        FirebaseHelper.logActivity(name + " updated their profile");
                        if (isAdded()) Toast.makeText(requireContext(), R.string.msg_profile_updated, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        if (isAdded()) Toast.makeText(requireContext(), getString(R.string.fmt_auth_failed, e.getMessage()), Toast.LENGTH_LONG).show();
                    });
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_logout, (d, w) -> {
                    FirebaseHelper.logActivity(AppSession.userName + " logged out");
                    FirebaseAuth.getInstance().signOut();
                    AppSession.signOutUser(requireContext());
                    Toast.makeText(requireContext(), R.string.msg_logged_out, Toast.LENGTH_SHORT).show();
                    goToLogin();
                })
                .show();
    }

    private void confirmDeleteAccount() {
        FirebaseUser user = FirebaseHelper.currentUser();
        if (user == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_account_title)
                .setMessage(R.string.dialog_delete_account_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (d, w) -> {
                    String uid = user.getUid();
                    FirebaseHelper.users().document(uid).delete()
                            .addOnSuccessListener(x -> user.delete()
                                    .addOnSuccessListener(y -> {
                                        AppSession.signOutUser(requireContext());
                                        Toast.makeText(requireContext(), R.string.msg_account_deleted, Toast.LENGTH_SHORT).show();
                                        goToLogin();
                                    })
                                    .addOnFailureListener(e -> {
                                        if (profile != null) FirebaseHelper.users().document(uid).set(profile);
                                        Toast.makeText(requireContext(), R.string.msg_relogin_needed, Toast.LENGTH_LONG).show();
                                    }))
                            .addOnFailureListener(e -> Toast.makeText(requireContext(), getString(R.string.fmt_auth_failed, e.getMessage()), Toast.LENGTH_LONG).show());
                })
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
