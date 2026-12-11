package com.example.creditcardexpensetracker;

import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;

import com.example.creditcardexpensetracker.data.AppDatabase;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.data.Setting;
import com.example.creditcardexpensetracker.logic.PinHasher;
import com.example.creditcardexpensetracker.util.AppSession;

public class TestHelper {

    public static Context context() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext();
    }

    public static AppDatabase freshDb() {
        AppDatabase db = AppDatabase.getDatabase(context());
        db.clearAllTables();
        AppSession.logout(context());
        return db;
    }

    public static long addMember(AppDatabase db, String name, boolean admin) {
        Member m = new Member();
        m.name = name;
        m.admin = admin;
        return db.memberDao().insert(m);
    }

    public static void setupWithPin(AppDatabase db, String pin) {
        String salt = PinHasher.newSalt();
        db.settingDao().put(new Setting("pin_salt", salt));
        db.settingDao().put(new Setting("pin_hash", PinHasher.hash(pin, salt)));
        db.settingDao().put(new Setting("card_name", "Test Card"));
    }

    public static void waitABit() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException ignored) {
        }
    }
}
