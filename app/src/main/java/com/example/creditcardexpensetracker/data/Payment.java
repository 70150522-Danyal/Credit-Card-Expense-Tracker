package com.example.creditcardexpensetracker.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "payments")
public class Payment {

    @PrimaryKey(autoGenerate = true)
    public long id;
    public long memberId;
    public String date;
    public long amountPaisa;
    public Long linkedExpenseId;
    public String note;
    public String receiptPath;
}
