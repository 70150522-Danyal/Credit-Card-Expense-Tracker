package com.example.creditcardexpensetracker.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    long insert(Expense expense);

    @Update
    void update(Expense expense);

    @Delete
    void delete(Expense expense);

    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    LiveData<List<Expense>> getAll();

    @Query("SELECT * FROM expenses WHERE memberId = :memberId ORDER BY dueDate, date, id")
    List<Expense> getForMemberNow(long memberId);

    @Query("SELECT * FROM expenses WHERE id = :id")
    Expense getById(long id);
}
