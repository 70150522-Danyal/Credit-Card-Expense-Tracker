package com.example.creditcardexpensetracker.data;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.example.creditcardexpensetracker.logic.FeeRates;
import com.example.creditcardexpensetracker.logic.PinHasher;
import com.example.creditcardexpensetracker.util.AppSession;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public class AppRepository {

    public interface Callback<T> {
        void done(T result);
    }

    public static final String PIN_HASH = "pin_hash";
    public static final String PIN_SALT = "pin_salt";
    public static final String CARD_NAME = "card_name";
    public static final String FTF_PCT = "ftf_pct";
    public static final String FED_PCT = "fed_pct";
    public static final String ADV_TAX_PCT = "adv_tax_pct";
    public static final String IT_TAX_PCT = "it_tax_pct";

    private AppDatabase db;
    private ExecutorService executor = AppDatabase.databaseWriteExecutor;
    private Handler main = new Handler(Looper.getMainLooper());

    private LiveData<List<Member>> mActiveMembers;
    private LiveData<List<Member>> mAllMembers;
    private LiveData<List<Expense>> mAllExpenses;
    private LiveData<List<Payment>> mAllPayments;

    public AppRepository(Application application) {
        db = AppDatabase.getDatabase(application);
        mActiveMembers = db.memberDao().getActive();
        mAllMembers = db.memberDao().getAll();
        mAllExpenses = db.expenseDao().getAll();
        mAllPayments = db.paymentDao().getAll();
    }

    public void execute(Runnable r) {
        executor.execute(r);
    }

    private <T> void post(Callback<T> cb, T value) {
        if (cb != null) main.post(() -> cb.done(value));
    }

    public LiveData<List<Member>> getActiveMembers() {
        return mActiveMembers;
    }

    public LiveData<List<Member>> getAllMembers() {
        return mAllMembers;
    }

    public LiveData<List<Expense>> getAllExpenses() {
        return mAllExpenses;
    }

    public LiveData<List<Payment>> getAllPayments() {
        return mAllPayments;
    }

    public void isSetupDone(Callback<Boolean> cb) {
        executor.execute(() -> post(cb, db.settingDao().get(PIN_HASH) != null));
    }

    public void setup(String adminName, String cardName, String pin, Callback<Long> cb) {
        executor.execute(() -> {
            Member admin = new Member();
            admin.name = adminName;
            admin.admin = true;
            long id = db.memberDao().insert(admin);

            String salt = PinHasher.newSalt();
            SettingDao s = db.settingDao();
            s.put(new Setting(PIN_SALT, salt));
            s.put(new Setting(PIN_HASH, PinHasher.hash(pin, salt)));
            s.put(new Setting(CARD_NAME, cardName));
            s.put(new Setting(FTF_PCT, "4"));
            s.put(new Setting(FED_PCT, "16"));
            s.put(new Setting(ADV_TAX_PCT, "0.5"));
            s.put(new Setting(IT_TAX_PCT, "5"));
            post(cb, id);
        });
    }

    public void setupDemo(Callback<Void> cb) {
        setup("Ali", "HBL Visa Gold", "1234", id -> executor.execute(() -> {
            fillDemo();
            post(cb, null);
        }));
    }

    public void addDemoData(Callback<Void> cb) {
        if (!AppSession.adminUnlocked) return;
        executor.execute(() -> {
            fillDemo();
            post(cb, null);
        });
    }

    private void fillDemo() {
        Map<String, String> settings = new HashMap<>();
        for (Setting s : db.settingDao().getAll()) settings.put(s.key, s.value);
        db.runInTransaction(() -> new DemoData(db, ratesFrom(settings), LocalDate.now()).fill());
    }

    public void checkPin(String pin, Callback<Boolean> cb) {
        executor.execute(() -> {
            String salt = db.settingDao().get(PIN_SALT);
            String hash = db.settingDao().get(PIN_HASH);
            post(cb, PinHasher.matches(pin, salt, hash));
        });
    }

    public void changePin(String current, String newPin, Callback<Boolean> cb) {
        executor.execute(() -> {
            String salt = db.settingDao().get(PIN_SALT);
            String hash = db.settingDao().get(PIN_HASH);
            if (!PinHasher.matches(current, salt, hash)) {
                post(cb, false);
                return;
            }
            String newSalt = PinHasher.newSalt();
            db.settingDao().put(new Setting(PIN_SALT, newSalt));
            db.settingDao().put(new Setting(PIN_HASH, PinHasher.hash(newPin, newSalt)));
            post(cb, true);
        });
    }

    public void getSettings(Callback<Map<String, String>> cb) {
        executor.execute(() -> {
            Map<String, String> map = new HashMap<>();
            for (Setting s : db.settingDao().getAll()) {
                if (!s.key.equals(PIN_HASH) && !s.key.equals(PIN_SALT)) map.put(s.key, s.value);
            }
            post(cb, map);
        });
    }

    public static FeeRates ratesFrom(Map<String, String> settings) {
        try {
            return new FeeRates(settings.get(FTF_PCT), settings.get(FED_PCT), settings.get(ADV_TAX_PCT), settings.get(IT_TAX_PCT));
        } catch (Exception e) {
            return new FeeRates();
        }
    }

    public void saveSettings(Map<String, String> values, Callback<Void> cb) {
        if (!AppSession.adminUnlocked) return;
        executor.execute(() -> {
            for (String key : values.keySet()) {
                db.settingDao().put(new Setting(key, values.get(key)));
            }
            post(cb, null);
        });
    }

    public void getMember(long id, Callback<Member> cb) {
        executor.execute(() -> post(cb, db.memberDao().getById(id)));
    }

    public void addMember(String name, Callback<Void> cb) {
        if (!AppSession.adminUnlocked) return;
        executor.execute(() -> {
            Member m = new Member();
            m.name = name;
            db.memberDao().insert(m);
            post(cb, null);
        });
    }

    public void updateMember(Member m, Callback<Void> cb) {
        if (!AppSession.adminUnlocked) return;
        executor.execute(() -> {
            db.memberDao().update(m);
            post(cb, null);
        });
    }

    public void renameMember(long id, String name, Callback<Boolean> cb) {
        if (!AppSession.adminUnlocked && id != AppSession.currentMemberId) {
            post(cb, false);
            return;
        }
        executor.execute(() -> {
            Member m = db.memberDao().getById(id);
            if (m == null) {
                post(cb, false);
                return;
            }
            m.name = name;
            db.memberDao().update(m);
            post(cb, true);
        });
    }

    public void getExpense(long id, Callback<Expense> cb) {
        executor.execute(() -> post(cb, db.expenseDao().getById(id)));
    }

    public void saveExpense(Expense e, Callback<Void> cb) {
        if (!AppSession.adminUnlocked) return;
        executor.execute(() -> {
            if (e.id == 0) {
                db.expenseDao().insert(e);
            } else {
                db.expenseDao().update(e);
            }
            post(cb, null);
        });
    }

    public void deleteExpense(Expense e, Callback<Void> cb) {
        if (!AppSession.adminUnlocked) return;
        executor.execute(() -> {
            db.paymentDao().unlink(e.id);
            db.expenseDao().delete(e);
            post(cb, null);
        });
    }

    public void addPayment(Payment p, Callback<Boolean> cb) {
        if (p.memberId != AppSession.currentMemberId || p.amountPaisa <= 0) {
            post(cb, false);
            return;
        }
        executor.execute(() -> {
            db.paymentDao().insert(p);
            post(cb, true);
        });
    }
}
