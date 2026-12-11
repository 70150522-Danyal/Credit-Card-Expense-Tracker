package com.example.creditcardexpensetracker.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "expenses")
public class Expense {

    @PrimaryKey(autoGenerate = true)
    public long id;
    public long memberId;
    public String date;
    public String description;
    public String currency;
    public String amountForeign;
    public String fxRate;
    public boolean itService;
    public long basePaisa;
    public long ftfPaisa;
    public long fedPaisa;
    public long advTaxPaisa;
    public long itTaxPaisa;
    public long totalPaisa;
    public String dueDate;

    public boolean isForeign() {
        return currency != null && !currency.equals("PKR");
    }
}
