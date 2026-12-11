package com.example.creditcardexpensetracker.logic;

import java.time.LocalDate;
import java.util.List;

public class CycleCalc {

    public static CycleFigures compute(List<Fifo.Item> items, List<Fifo.Pay> pays, LocalDate today) {
        String upcoming = DueDates.upcomingNinth(today).toString();
        String todayStr = today.toString();

        long paidTotal = 0;
        for (Fifo.Pay p : pays) paidTotal += p.amount;

        long dueBy = 0, pastDue = 0, all = 0;
        for (Fifo.Item it : items) {
            all += it.total;
            if (it.dueDate.compareTo(upcoming) <= 0) dueBy += it.total;
            if (it.dueDate.compareTo(todayStr) < 0) pastDue += it.total;
        }

        CycleFigures f = new CycleFigures();
        f.dueByUpcoming = Math.max(0, dueBy - paidTotal);
        f.overdue = Math.max(0, pastDue - paidTotal);
        f.outstanding = Math.max(0, all - paidTotal);
        f.credit = Math.max(0, paidTotal - all);
        return f;
    }
}
