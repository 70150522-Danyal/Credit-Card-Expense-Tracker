package com.example.creditcardexpensetracker;

import static org.junit.Assert.assertEquals;

import com.example.creditcardexpensetracker.logic.Fifo;
import com.example.creditcardexpensetracker.logic.FifoResult;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FifoTest {

    private List<Fifo.Item> twoExpenses() {
        List<Fifo.Item> items = new ArrayList<>();
        items.add(new Fifo.Item(2, "2026-12-09", "2026-11-15", 50000));
        items.add(new Fifo.Item(1, "2026-11-09", "2026-10-10", 100000));
        return items;
    }

    @Test
    public void partialPayment_goesToOldestFirst() {
        FifoResult r = Fifo.apply(twoExpenses(), Arrays.asList(new Fifo.Pay(60000, null)));
        assertEquals(60000, r.paidFor(1));
        assertEquals(FifoResult.PARTIAL, r.statusFor(1));
        assertEquals(0, r.paidFor(2));
        assertEquals(FifoResult.UNPAID, r.statusFor(2));
        assertEquals(0, r.credit);
    }

    @Test
    public void exactPayment() {
        FifoResult r = Fifo.apply(twoExpenses(), Arrays.asList(new Fifo.Pay(150000, null)));
        assertEquals(FifoResult.PAID, r.statusFor(1));
        assertEquals(FifoResult.PAID, r.statusFor(2));
        assertEquals(0, r.credit);
    }

    @Test
    public void overpayment_becomesCredit() {
        FifoResult r = Fifo.apply(twoExpenses(), Arrays.asList(new Fifo.Pay(170000, null)));
        assertEquals(FifoResult.PAID, r.statusFor(2));
        assertEquals(20000, r.credit);
    }

    @Test
    public void linkedPayment_paysItsOwnExpense() {
        FifoResult r = Fifo.apply(twoExpenses(), Arrays.asList(new Fifo.Pay(50000, 2L)));
        assertEquals(FifoResult.PAID, r.statusFor(2));
        assertEquals(FifoResult.UNPAID, r.statusFor(1));
    }

    @Test
    public void linkedPaymentTooBig_extraGoesToPool() {
        FifoResult r = Fifo.apply(twoExpenses(), Arrays.asList(new Fifo.Pay(80000, 2L)));
        assertEquals(FifoResult.PAID, r.statusFor(2));
        assertEquals(30000, r.paidFor(1));
        assertEquals(FifoResult.PARTIAL, r.statusFor(1));
    }

    @Test
    public void mixedLinkedAndPool() {
        FifoResult r = Fifo.apply(twoExpenses(), Arrays.asList(
                new Fifo.Pay(20000, 2L),
                new Fifo.Pay(110000, null)));
        assertEquals(FifoResult.PAID, r.statusFor(1));
        assertEquals(30000, r.paidFor(2));
        assertEquals(FifoResult.PARTIAL, r.statusFor(2));
    }

    @Test
    public void sameDueDate_orderedByDateThenId() {
        List<Fifo.Item> items = new ArrayList<>();
        items.add(new Fifo.Item(5, "2026-12-09", "2026-11-12", 1000));
        items.add(new Fifo.Item(4, "2026-12-09", "2026-11-12", 1000));
        items.add(new Fifo.Item(3, "2026-12-09", "2026-11-14", 1000));
        FifoResult r = Fifo.apply(items, Arrays.asList(new Fifo.Pay(1500, null)));
        assertEquals(1000, r.paidFor(4));
        assertEquals(500, r.paidFor(5));
        assertEquals(0, r.paidFor(3));
    }
}
