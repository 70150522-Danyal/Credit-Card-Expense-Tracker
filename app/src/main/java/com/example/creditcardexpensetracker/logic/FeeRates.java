package com.example.creditcardexpensetracker.logic;

import java.math.BigDecimal;

public class FeeRates {

    public BigDecimal ftfPct = new BigDecimal("4");
    public BigDecimal fedPct = new BigDecimal("16");
    public BigDecimal advTaxPct = new BigDecimal("0.5");
    public BigDecimal itTaxPct = new BigDecimal("5");

    public FeeRates() {
    }

    public FeeRates(String ftf, String fed, String adv, String it) {
        ftfPct = new BigDecimal(ftf);
        fedPct = new BigDecimal(fed);
        advTaxPct = new BigDecimal(adv);
        itTaxPct = new BigDecimal(it);
    }
}
