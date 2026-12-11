package com.example.creditcardexpensetracker.logic;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Money {

    public static BigDecimal round2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static long toPaisa(BigDecimal value) {
        return round2(value).movePointRight(2).longValueExact();
    }

    public static BigDecimal fromPaisa(long paisa) {
        return BigDecimal.valueOf(paisa, 2);
    }

    public static BigDecimal parse(String text) {
        if (text == null) return null;
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
