package com.example.creditcardexpensetracker.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Formatters {

    private static final DateTimeFormatter SHOW = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US);
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("d MMM", Locale.US);

    public static String pkr(long paisa) {
        DecimalFormat df = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "PKR " + df.format(paisa / 100.0);
    }

    public static String date(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "";
        return LocalDate.parse(isoDate).format(SHOW);
    }

    public static String shortDate(String isoDate) {
        return LocalDate.parse(isoDate).format(SHORT);
    }

    public static String today() {
        return LocalDate.now().toString();
    }
}
