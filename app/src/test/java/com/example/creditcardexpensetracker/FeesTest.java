package com.example.creditcardexpensetracker;

import static org.junit.Assert.assertEquals;

import com.example.creditcardexpensetracker.logic.FeeBreakdown;
import com.example.creditcardexpensetracker.logic.FeeRates;
import com.example.creditcardexpensetracker.logic.Fees;

import org.junit.Test;

import java.math.BigDecimal;

public class FeesTest {

    private FeeBreakdown usd(String amount, String rate, boolean it) {
        return Fees.compute("USD", new BigDecimal(amount), new BigDecimal(rate), it, new FeeRates());
    }

    @Test
    public void amazonExample_notIt() {
        FeeBreakdown b = usd("46", "278.95", false);
        assertEquals(new BigDecimal("12831.70"), b.base);
        assertEquals(new BigDecimal("513.27"), b.ftf);
        assertEquals(new BigDecimal("82.12"), b.fed);
        assertEquals(new BigDecimal("64.16"), b.advTax);
        assertEquals(new BigDecimal("0.00"), b.itTax);
        assertEquals(new BigDecimal("659.55"), b.fees());
        assertEquals(new BigDecimal("13491.25"), b.total());
    }

    @Test
    public void netflixExample_itService() {
        FeeBreakdown b = usd("9", "278.75", true);
        assertEquals(new BigDecimal("2508.75"), b.base);
        assertEquals(new BigDecimal("100.35"), b.ftf);
        assertEquals(new BigDecimal("16.06"), b.fed);
        assertEquals(new BigDecimal("12.54"), b.advTax);
        assertEquals(new BigDecimal("125.44"), b.itTax);
        assertEquals(new BigDecimal("254.39"), b.fees());
        assertEquals(new BigDecimal("2763.14"), b.total());
    }

    @Test
    public void pkrHasNoFees() {
        FeeBreakdown b = Fees.compute("PKR", new BigDecimal("1500"), BigDecimal.ONE, true, new FeeRates());
        assertEquals(new BigDecimal("1500.00"), b.base);
        assertEquals(new BigDecimal("0.00"), b.fees());
        assertEquals(new BigDecimal("1500.00"), b.total());
    }

    @Test
    public void customRates() {
        FeeRates r = new FeeRates("5", "10", "1", "0");
        FeeBreakdown b = Fees.compute("EUR", new BigDecimal("10"), new BigDecimal("300"), false, r);
        assertEquals(new BigDecimal("150.00"), b.ftf);
        assertEquals(new BigDecimal("15.00"), b.fed);
        assertEquals(new BigDecimal("30.00"), b.advTax);
    }
}
