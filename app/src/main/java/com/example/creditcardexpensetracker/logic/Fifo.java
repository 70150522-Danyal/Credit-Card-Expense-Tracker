package com.example.creditcardexpensetracker.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Fifo {

    public static class Item {
        public long id;
        public String dueDate;
        public String date;
        public long total;

        public Item(long id, String dueDate, String date, long total) {
            this.id = id;
            this.dueDate = dueDate;
            this.date = date;
            this.total = total;
        }
    }

    public static class Pay {
        public long amount;
        public Long linkedExpenseId;

        public Pay(long amount, Long linkedExpenseId) {
            this.amount = amount;
            this.linkedExpenseId = linkedExpenseId;
        }
    }

    public static FifoResult apply(List<Item> items, List<Pay> pays) {
        List<Item> sorted = new ArrayList<>(items);
        Collections.sort(sorted, (a, b) -> {
            int c = a.dueDate.compareTo(b.dueDate);
            if (c != 0) return c;
            c = a.date.compareTo(b.date);
            if (c != 0) return c;
            return Long.compare(a.id, b.id);
        });

        Map<Long, Long> remaining = new HashMap<>();
        for (Item it : sorted) {
            remaining.put(it.id, it.total);
        }

        long pool = 0;
        for (Pay p : pays) {
            if (p.linkedExpenseId != null && remaining.containsKey(p.linkedExpenseId)) {
                long left = remaining.get(p.linkedExpenseId);
                long used = Math.min(left, p.amount);
                remaining.put(p.linkedExpenseId, left - used);
                pool += p.amount - used;
            } else {
                pool += p.amount;
            }
        }

        for (Item it : sorted) {
            long left = remaining.get(it.id);
            if (pool <= 0) break;
            long used = Math.min(left, pool);
            remaining.put(it.id, left - used);
            pool -= used;
        }

        FifoResult result = new FifoResult();
        for (Item it : sorted) {
            long left = remaining.get(it.id);
            long paid = it.total - left;
            result.paid.put(it.id, paid);
            if (left == 0) {
                result.status.put(it.id, FifoResult.PAID);
            } else if (paid > 0) {
                result.status.put(it.id, FifoResult.PARTIAL);
            } else {
                result.status.put(it.id, FifoResult.UNPAID);
            }
        }
        result.credit = pool;
        return result;
    }
}
