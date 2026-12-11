package com.example.creditcardexpensetracker;

import static org.junit.Assert.assertEquals;

import com.example.creditcardexpensetracker.logic.DueDates;

import org.junit.Test;

import java.time.LocalDate;

public class DueDatesTest {

    private String due(String date) {
        return DueDates.dueDate(LocalDate.parse(date)).toString();
    }

    @Test
    public void cutoffDay_dependsOnMonthLength() {
        assertEquals(21, DueDates.cutoffDay(2026, 7));
        assertEquals(20, DueDates.cutoffDay(2026, 6));
        assertEquals(20, DueDates.cutoffDay(2026, 2));
        assertEquals(20, DueDates.cutoffDay(2028, 2));
    }

    @Test
    public void thirtyOneDayMonth() {
        assertEquals("2026-08-09", due("2026-07-21"));
        assertEquals("2026-09-09", due("2026-07-22"));
    }

    @Test
    public void thirtyDayMonth() {
        assertEquals("2026-07-09", due("2026-06-20"));
        assertEquals("2026-08-09", due("2026-06-21"));
    }

    @Test
    public void february() {
        assertEquals("2026-03-09", due("2026-02-20"));
        assertEquals("2026-04-09", due("2026-02-21"));
        assertEquals("2026-04-09", due("2026-02-28"));
        assertEquals("2028-04-09", due("2028-02-29"));
    }

    @Test
    public void yearRollover() {
        assertEquals("2027-01-09", due("2026-11-30"));
        assertEquals("2027-01-09", due("2026-12-21"));
        assertEquals("2027-02-09", due("2026-12-22"));
    }

    @Test
    public void upcomingNinth() {
        assertEquals("2026-10-09", DueDates.upcomingNinth(LocalDate.parse("2026-10-09")).toString());
        assertEquals("2026-11-09", DueDates.upcomingNinth(LocalDate.parse("2026-10-10")).toString());
        assertEquals("2027-01-09", DueDates.upcomingNinth(LocalDate.parse("2026-12-15")).toString());
    }
}
