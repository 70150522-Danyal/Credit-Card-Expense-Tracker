package com.example.creditcardexpensetracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.creditcardexpensetracker.data.AppDatabase;
import com.example.creditcardexpensetracker.data.DemoData;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.data.Payment;
import com.example.creditcardexpensetracker.data.Setting;
import com.example.creditcardexpensetracker.logic.FeeRates;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class DatabaseTest {

    private AppDatabase db;

    @Before
    public void createDb() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class).allowMainThreadQueries().build();
    }

    @After
    public void closeDb() {
        db.close();
    }

    private long addMember(String name, boolean admin) {
        Member m = new Member();
        m.name = name;
        m.admin = admin;
        return db.memberDao().insert(m);
    }

    private long addExpense(long memberId, String desc, long total) {
        Expense e = new Expense();
        e.memberId = memberId;
        e.date = "2026-11-14";
        e.dueDate = "2026-12-09";
        e.description = desc;
        e.currency = "PKR";
        e.amountForeign = "100.00";
        e.fxRate = "1";
        e.totalPaisa = total;
        e.basePaisa = total;
        return db.expenseDao().insert(e);
    }

    @Test
    public void insertAndReadMembers() {
        addMember("Ali", true);
        addMember("Sara", false);
        List<Member> list = db.memberDao().getActiveNow();
        assertEquals(2, list.size());
        assertEquals("Ali", list.get(0).name);
        assertEquals("Ali", db.memberDao().getAdmin().name);
    }

    @Test
    public void removedMemberIsHidden() {
        long id = addMember("Sara", false);
        addMember("Ali", true);
        Member sara = db.memberDao().getById(id);
        sara.active = false;
        db.memberDao().update(sara);
        List<Member> list = db.memberDao().getActiveNow();
        assertEquals(1, list.size());
        assertEquals("Ali", list.get(0).name);
    }

    @Test
    public void expensesAndPaymentsForMember() {
        long sara = addMember("Sara", false);
        long ali = addMember("Ali", true);
        addExpense(sara, "Netflix", 276314);
        addExpense(ali, "Fuel", 500000);

        Payment p = new Payment();
        p.memberId = sara;
        p.date = "2026-11-20";
        p.amountPaisa = 100000;
        db.paymentDao().insert(p);

        assertEquals(1, db.expenseDao().getForMemberNow(sara).size());
        assertEquals("Netflix", db.expenseDao().getForMemberNow(sara).get(0).description);
        assertEquals(1, db.paymentDao().getForMemberNow(sara).size());
        assertEquals(0, db.paymentDao().getForMemberNow(ali).size());
    }

    @Test
    public void deletingExpenseMakesLinkedPaymentsPool() {
        long sara = addMember("Sara", false);
        long expenseId = addExpense(sara, "Daraz", 420000);

        Payment p = new Payment();
        p.memberId = sara;
        p.date = "2026-12-01";
        p.amountPaisa = 420000;
        p.linkedExpenseId = expenseId;
        db.paymentDao().insert(p);

        db.paymentDao().unlink(expenseId);
        db.expenseDao().delete(db.expenseDao().getById(expenseId));

        assertNull(db.expenseDao().getById(expenseId));
        List<Payment> payments = db.paymentDao().getForMemberNow(sara);
        assertEquals(1, payments.size());
        assertNull(payments.get(0).linkedExpenseId);
    }

    @Test
    public void demoDataUsesExistingMembers() {
        long ali = addMember("Ali", true);
        long sara = addMember("Sara", false);
        new DemoData(db, new FeeRates(), LocalDate.parse("2026-12-13")).fill();
        assertEquals(2, db.memberDao().getActiveNow().size());
        assertEquals(3, db.expenseDao().getForMemberNow(ali).size());
        assertEquals(3, db.expenseDao().getForMemberNow(sara).size());
        assertEquals(1, db.paymentDao().getForMemberNow(sara).size());
    }

    @Test
    public void settingsReplaceOldValue() {
        db.settingDao().put(new Setting("card_name", "HBL"));
        db.settingDao().put(new Setting("card_name", "Meezan"));
        assertEquals("Meezan", db.settingDao().get("card_name"));
        assertEquals(1, db.settingDao().getAll().size());
    }
}
