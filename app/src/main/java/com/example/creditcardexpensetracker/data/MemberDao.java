package com.example.creditcardexpensetracker.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MemberDao {

    @Insert
    long insert(Member member);

    @Update
    void update(Member member);

    @Query("SELECT * FROM members WHERE active = 1 ORDER BY admin DESC, name")
    LiveData<List<Member>> getActive();

    @Query("SELECT * FROM members WHERE active = 1 ORDER BY admin DESC, name")
    List<Member> getActiveNow();

    @Query("SELECT * FROM members")
    LiveData<List<Member>> getAll();

    @Query("SELECT * FROM members WHERE id = :id")
    Member getById(long id);

    @Query("SELECT * FROM members WHERE admin = 1 LIMIT 1")
    Member getAdmin();
}
