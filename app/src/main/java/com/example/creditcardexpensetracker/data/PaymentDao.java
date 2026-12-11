package com.example.creditcardexpensetracker.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PaymentDao {

    @Insert
    long insert(Payment payment);

    @Query("SELECT * FROM payments ORDER BY date DESC, id DESC")
    LiveData<List<Payment>> getAll();

    @Query("SELECT * FROM payments WHERE memberId = :memberId ORDER BY date DESC, id DESC")
    List<Payment> getForMemberNow(long memberId);

    @Query("UPDATE payments SET linkedExpenseId = NULL WHERE linkedExpenseId = :expenseId")
    void unlink(long expenseId);
}
