package com.example.creditcardexpensetracker.util;

import android.content.Context;
import android.content.SharedPreferences;

public class AppSession {
    public static long currentMemberId = -1;
    public static boolean adminUnlocked = false;

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("app", Context.MODE_PRIVATE);
    }

    public static void load(Context context) {
        currentMemberId = prefs(context).getLong("current_member_id", -1);
    }

    public static void setCurrentMember(Context context, long id) {
        currentMemberId = id;
        prefs(context).edit().putLong("current_member_id", id).apply();
    }

    public static void logout(Context context) {
        adminUnlocked = false;
        setCurrentMember(context, -1);
    }
}
