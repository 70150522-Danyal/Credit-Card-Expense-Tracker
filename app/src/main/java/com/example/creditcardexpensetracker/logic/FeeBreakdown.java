package com.example.creditcardexpensetracker.logic;

import java.math.BigDecimal;

public class FeeBreakdown {

    public BigDecimal base = BigDecimal.ZERO;
    public BigDecimal ftf = BigDecimal.ZERO;
    public BigDecimal fed = BigDecimal.ZERO;
    public BigDecimal advTax = BigDecimal.ZERO;
    public BigDecimal itTax = BigDecimal.ZERO;

    public BigDecimal fees() {
        return ftf.add(fed).add(advTax).add(itTax);
    }

    public BigDecimal total() {
        return base.add(fees());
    }
}
