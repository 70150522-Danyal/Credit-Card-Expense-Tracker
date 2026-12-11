package com.example.creditcardexpensetracker.logic;

import java.time.LocalDate;
import java.time.YearMonth;

public class DueDates {

    public static int cutoffDay(int year, int month) {
        if (YearMonth.of(year, month).lengthOfMonth() == 31) {
            return 21;
        }
        return 20;
    }

    public static LocalDate dueDate(LocalDate expenseDate) {
        int cutoff = cutoffDay(expenseDate.getYear(), expenseDate.getMonthValue());
        int add = expenseDate.getDayOfMonth() <= cutoff ? 1 : 2;
        return expenseDate.withDayOfMonth(1).plusMonths(add).withDayOfMonth(9);
    }

    public static LocalDate upcomingNinth(LocalDate today) {
        if (today.getDayOfMonth() <= 9) {
            return today.withDayOfMonth(9);
        }
        return today.withDayOfMonth(1).plusMonths(1).withDayOfMonth(9);
    }
}
