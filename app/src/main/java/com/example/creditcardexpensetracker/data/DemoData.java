package com.example.creditcardexpensetracker.data;

import com.example.creditcardexpensetracker.logic.DueDates;
import com.example.creditcardexpensetracker.logic.FeeBreakdown;
import com.example.creditcardexpensetracker.logic.FeeRates;
import com.example.creditcardexpensetracker.logic.Fees;
import com.example.creditcardexpensetracker.logic.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DemoData {

    private final AppDatabase db;
    private final FeeRates rates;
    private final LocalDate today;

    public DemoData(AppDatabase db, FeeRates rates, LocalDate today) {
        this.db = db;
        this.rates = rates;
        this.today = today;
    }

    public void fill() {
        List<Member> members = db.memberDao().getActiveNow();
        if (members.size() < 2) {
            member("Sara");
            member("Usman");
            member("Ayesha");
            members = db.memberDao().getActiveNow();
        }

        String[][] items = {
                {"Groceries Imtiaz", "PKR", "8450", "1", "0"},
                {"Netflix", "USD", "9", "278.75", "1"},
                {"Amazon", "USD", "46", "278.95", "0"},
                {"Khaadi", "PKR", "6500", "1", "0"},
                {"Fuel", "PKR", "5000", "1", "0"},
                {"Daraz order", "PKR", "4200", "1", "0"},
                {"Spotify", "USD", "4.99", "279.10", "1"},
                {"Foodpanda", "PKR", "1850", "1", "0"},
                {"Electricity bill", "PKR", "12300", "1", "0"},
                {"Steam game", "USD", "19.99", "279.40", "1"},
                {"Mobile package", "PKR", "1200", "1", "0"},
                {"Uber", "PKR", "950", "1", "0"}
        };
        int[] daysAgo = {48, 40, 33, 27, 21, 16, 12, 9, 6, 4, 2, 1};

        for (int i = 0; i < members.size(); i++) {
            long id = members.get(i).id;
            List<Long> ids = new ArrayList<>();
            long total = 0;
            for (int k = 0; k < 3; k++) {
                int n = (i * 3 + k) % items.length;
                String[] it = items[n];
                long e = expense(id, daysAgo[(k * 4 + i) % daysAgo.length], it[0], it[1], it[2], it[3], it[4].equals("1"));
                ids.add(e);
                total += db.expenseDao().getById(e).totalPaisa;
            }
            int pattern = i % 4;
            if (pattern == 1) {
                payment(id, 10, total / 3, null, "Easypaisa");
            } else if (pattern == 2) {
                long first = db.expenseDao().getById(ids.get(0)).totalPaisa;
                payment(id, 8, first, ids.get(0), "Bank transfer");
            } else if (pattern == 3) {
                payment(id, 5, total + 250000, null, "Cash");
            }
        }
    }

    private long member(String name) {
        for (Member m : db.memberDao().getActiveNow()) {
            if (m.name.equalsIgnoreCase(name)) return m.id;
        }
        Member m = new Member();
        m.name = name;
        return db.memberDao().insert(m);
    }

    private long expense(long memberId, int daysAgo, String desc, String currency, String amount, String fx, boolean it) {
        LocalDate date = today.minusDays(daysAgo);
        FeeBreakdown b = Fees.compute(currency, new BigDecimal(amount), new BigDecimal(fx), it, rates);
        Expense e = new Expense();
        e.memberId = memberId;
        e.date = date.toString();
        e.description = desc;
        e.currency = currency;
        e.amountForeign = Money.round2(new BigDecimal(amount)).toPlainString();
        e.fxRate = fx;
        e.itService = it;
        e.basePaisa = Money.toPaisa(b.base);
        e.ftfPaisa = Money.toPaisa(b.ftf);
        e.fedPaisa = Money.toPaisa(b.fed);
        e.advTaxPaisa = Money.toPaisa(b.advTax);
        e.itTaxPaisa = Money.toPaisa(b.itTax);
        e.totalPaisa = Money.toPaisa(b.total());
        e.dueDate = DueDates.dueDate(date).toString();
        return db.expenseDao().insert(e);
    }

    private void payment(long memberId, int daysAgo, long paisa, Long linked, String note) {
        Payment p = new Payment();
        p.memberId = memberId;
        p.date = today.minusDays(daysAgo).toString();
        p.amountPaisa = paisa;
        p.linkedExpenseId = linked;
        p.note = note;
        db.paymentDao().insert(p);
    }
}
