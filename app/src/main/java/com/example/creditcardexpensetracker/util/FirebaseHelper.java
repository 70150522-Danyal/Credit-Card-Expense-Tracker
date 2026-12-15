package com.example.creditcardexpensetracker.util;

import android.util.Log;

import com.example.creditcardexpensetracker.model.ActivityLog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseHelper {

    public static final String USERS = "users";
    public static final String NOTICES = "notices";
    public static final String ACTIVITY = "activity";

    public static FirebaseUser currentUser() {
        return FirebaseAuth.getInstance().getCurrentUser();
    }

    public static CollectionReference users() {
        return FirebaseFirestore.getInstance().collection(USERS);
    }

    public static CollectionReference notices() {
        return FirebaseFirestore.getInstance().collection(NOTICES);
    }

    public static DatabaseReference activity() {
        return FirebaseDatabase.getInstance().getReference(ACTIVITY);
    }

    public static void logActivity(String text) {
        try {
            ActivityLog log = new ActivityLog(text, AppSession.userName, System.currentTimeMillis());
            activity().push().setValue(log);
        } catch (Exception e) {
            Log.e("FirebaseHelper", "Could not save activity", e);
        }
    }
}
