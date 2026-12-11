package com.example.creditcardexpensetracker.ui.sample;

import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.data.Payment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SampleData {

    public static boolean setupDone = false;
    public static String cardName = "HBL Visa Gold";
    public static String pin = "1234";
    public static String ftfPct = "4";
    public static String fedPct = "16";
    public static String advTaxPct = "0.5";
    public static String itTaxPct = "5";

    public static List<Member> members = new ArrayList<>();
    public static List<Expense> expenses = new ArrayList<>();
    public static List<Payment> payments = new ArrayList<>();

    public static Map<Long, Long> paid = new HashMap<>();
    public static Map<Long, long[]> summary = new HashMap<>();

    private static long lastId = 100;

    static {
        members.add(new Member(1, "Ali", true));
        members.add(new Member(2, "Sara", false));
        members.add(new Member(3, "Usman", false));
        members.add(new Member(4, "Ayesha", false));

        addPkr(11, 1, "2026-11-05", "Groceries Imtiaz", 845000, "2026-12-09");
        addPkr(12, 1, "2026-11-25", "Fuel", 500000, "2027-01-09");
        Expense netflix = addPkr(21, 2, "2026-11-14", "Netflix", 276314, "2026-12-09");
        netflix.currency = "USD";
        netflix.amountForeign = "9.00";
        netflix.fxRate = "278.75";
        netflix.itService = true;
        netflix.basePaisa = 250875;
        netflix.ftfPaisa = 10035;
        netflix.fedPaisa = 1606;
        netflix.advTaxPaisa = 1254;
        netflix.itTaxPaisa = 12544;
        addPkr(22, 2, "2026-12-02", "Daraz order", 420000, "2027-01-09");
        Expense amazon = addPkr(31, 3, "2026-10-18", "Amazon", 1349125, "2026-11-09");
        amazon.currency = "USD";
        amazon.amountForeign = "46.00";
        amazon.fxRate = "278.95";
        amazon.basePaisa = 1283170;
        amazon.ftfPaisa = 51327;
        amazon.fedPaisa = 8212;
        amazon.advTaxPaisa = 6416;
        addPkr(32, 3, "2026-11-22", "Foodpanda", 185000, "2027-01-09");
        addPkr(41, 4, "2026-11-10", "Khaadi", 650000, "2026-12-09");
        addPkr(42, 4, "2026-12-05", "Mobile package", 120000, "2027-01-09");

        addPayment(51, 2, "2026-11-28", 200000, null, "Easypaisa");
        addPayment(52, 3, "2026-11-08", 1349125, 31L, "Bank transfer");
        addPayment(53, 4, "2026-12-03", 300000, null, "Cash");

        paid.put(21L, 200000L);
        paid.put(31L, 1349125L);
        paid.put(41L, 300000L);

        summary.put(1L, new long[]{1345000, 845000, 1345000});
        summary.put(2L, new long[]{496314, 76314, 496314});
        summary.put(3L, new long[]{185000, 0, 185000});
        summary.put(4L, new long[]{470000, 350000, 470000});
    }

    private static Expense addPkr(long id, long memberId, String date, String desc, long total, String due) {
        Expense e = new Expense();
        e.id = id;
        e.memberId = memberId;
        e.date = date;
        e.description = desc;
        e.currency = "PKR";
        e.amountForeign = String.valueOf(total / 100.0);
        e.fxRate = "1";
        e.basePaisa = total;
        e.totalPaisa = total;
        e.dueDate = due;
        expenses.add(e);
        return e;
    }

    private static void addPayment(long id, long memberId, String date, long amount, Long linked, String note) {
        Payment p = new Payment();
        p.id = id;
        p.memberId = memberId;
        p.date = date;
        p.amountPaisa = amount;
        p.linkedExpenseId = linked;
        p.note = note;
        payments.add(p);
    }

    public static long nextId() {
        lastId++;
        return lastId;
    }

    public static Member getMember(long id) {
        for (Member m : members) {
            if (m.id == id) return m;
        }
        return null;
    }

    public static Member getAdmin() {
        for (Member m : members) {
            if (m.admin) return m;
        }
        return null;
    }

    public static List<Member> activeMembers() {
        List<Member> list = new ArrayList<>();
        for (Member m : members) {
            if (m.active) list.add(m);
        }
        return list;
    }

    public static Expense getExpense(long id) {
        for (Expense e : expenses) {
            if (e.id == id) return e;
        }
        return null;
    }

    public static List<Expense> expensesFor(long memberId) {
        List<Expense> list = new ArrayList<>();
        for (Expense e : expenses) {
            if (e.memberId == memberId) list.add(e);
        }
        return list;
    }

    public static List<Payment> paymentsFor(long memberId) {
        List<Payment> list = new ArrayList<>();
        for (Payment p : payments) {
            if (p.memberId == memberId) list.add(p);
        }
        return list;
    }

    public static long paidFor(long expenseId) {
        Long v = paid.get(expenseId);
        return v == null ? 0 : v;
    }

    public static long[] summaryFor(long memberId) {
        long[] s = summary.get(memberId);
        return s == null ? new long[]{0, 0, 0} : s;
    }
}
