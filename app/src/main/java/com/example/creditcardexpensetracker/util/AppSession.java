package com.example.creditcardexpensetracker.util;

import android.content.Context;
import android.content.SharedPreferences;

public class AppSession {
    public static long currentMemberId = -1;
    public static boolean adminUnlocked = false;
    public static String userName = "";

    public static final String KEY_DARK_MODE = "dark_mode";
    public static final String KEY_DUE_REMINDER = "due_reminder";
    public static final String KEY_REMEMBER_EMAIL = "remember_email";
    public static final String KEY_SAVED_EMAIL = "saved_email";
    public static final String KEY_USER_NAME = "user_name";

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("app", Context.MODE_PRIVATE);
    }

    public static void load(Context context) {
        currentMemberId = prefs(context).getLong("current_member_id", -1);
        userName = prefs(context).getString(KEY_USER_NAME, "");
    }

    public static void setCurrentMember(Context context, long id) {
        currentMemberId = id;
        prefs(context).edit().putLong("current_member_id", id).apply();
    }

    public static void setUserName(Context context, String name) {
        userName = name;
        prefs(context).edit().putString(KEY_USER_NAME, name).apply();
    }

    public static boolean getBool(Context context, String key, boolean def) {
        return prefs(context).getBoolean(key, def);
    }

    public static void putBool(Context context, String key, boolean value) {
        prefs(context).edit().putBoolean(key, value).apply();
    }

    public static void logout(Context context) {
        adminUnlocked = false;
        setCurrentMember(context, -1);
    }

    public static void signOutUser(Context context) {
        logout(context);
        setUserName(context, "");
    }
}
