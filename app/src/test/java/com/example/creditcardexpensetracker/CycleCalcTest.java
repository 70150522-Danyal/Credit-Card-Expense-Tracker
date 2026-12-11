package com.example.creditcardexpensetracker;

import static org.junit.Assert.assertEquals;

import com.example.creditcardexpensetracker.logic.CycleCalc;
import com.example.creditcardexpensetracker.logic.CycleFigures;
import com.example.creditcardexpensetracker.logic.Fifo;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CycleCalcTest {

    private final LocalDate today = LocalDate.parse("2026-12-11");

    private List<Fifo.Item> items() {
        List<Fifo.Item> items = new ArrayList<>();
        items.add(new Fifo.Item(1, "2026-12-09", "2026-11-05", 80000));
        items.add(new Fifo.Item(2, "2027-01-09", "2026-11-25", 50000));
        items.add(new Fifo.Item(3, "2027-02-09", "2026-12-23", 30000));
        return items;
    }

    @Test
    public void noPayments() {
        CycleFigures f = CycleCalc.compute(items(), Collections.emptyList(), today);
        assertEquals(130000, f.dueByUpcoming);
        assertEquals(80000, f.overdue);
        assertEquals(160000, f.outstanding);
        assertEquals(0, f.credit);
    }

    @Test
    public void earlyPaymentOnNextMonth_stillLowersDueBy() {
        CycleFigures f = CycleCalc.compute(items(), Arrays.asList(new Fifo.Pay(30000, 3L)), today);
        assertEquals(100000, f.dueByUpcoming);
        assertEquals(50000, f.overdue);
    }

    @Test
    public void neverBelowZero_andCredit() {
        CycleFigures f = CycleCalc.compute(items(), Arrays.asList(new Fifo.Pay(200000, null)), today);
        assertEquals(0, f.dueByUpcoming);
        assertEquals(0, f.overdue);
        assertEquals(0, f.outstanding);
        assertEquals(40000, f.credit);
    }
}
