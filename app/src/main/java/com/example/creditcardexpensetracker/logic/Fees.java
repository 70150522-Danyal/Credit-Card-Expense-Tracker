package com.example.creditcardexpensetracker.logic;

import java.math.BigDecimal;

public class Fees {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public static FeeBreakdown compute(String currency, BigDecimal amount, BigDecimal fxRate, boolean itService, FeeRates rates) {
        FeeBreakdown b = new FeeBreakdown();
        if (currency == null || currency.equals("PKR")) {
            b.base = Money.round2(amount);
            b.ftf = Money.round2(BigDecimal.ZERO);
            b.fed = b.ftf;
            b.advTax = b.ftf;
            b.itTax = b.ftf;
            return b;
        }
        b.base = Money.round2(amount.multiply(fxRate));
        b.ftf = percent(b.base, rates.ftfPct);
        b.fed = percent(b.ftf, rates.fedPct);
        b.advTax = percent(b.base, rates.advTaxPct);
        if (itService) {
            b.itTax = percent(b.base, rates.itTaxPct);
        } else {
            b.itTax = Money.round2(BigDecimal.ZERO);
        }
        return b;
    }

    private static BigDecimal percent(BigDecimal value, BigDecimal pct) {
        return Money.round2(value.multiply(pct).divide(HUNDRED));
    }
}
