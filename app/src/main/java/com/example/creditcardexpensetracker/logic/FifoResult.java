package com.example.creditcardexpensetracker.logic;

import java.util.HashMap;
import java.util.Map;

public class FifoResult {

    public static final int PAID = 0;
    public static final int PARTIAL = 1;
    public static final int UNPAID = 2;

    public Map<Long, Long> paid = new HashMap<>();
    public Map<Long, Integer> status = new HashMap<>();
    public long credit;

    public long paidFor(long expenseId) {
        Long v = paid.get(expenseId);
        return v == null ? 0 : v;
    }

    public int statusFor(long expenseId) {
        Integer v = status.get(expenseId);
        return v == null ? UNPAID : v;
    }
}
