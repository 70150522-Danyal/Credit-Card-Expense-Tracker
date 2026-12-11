package com.example.creditcardexpensetracker.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SettingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void put(Setting setting);

    @Query("SELECT value FROM settings WHERE `key` = :key")
    String get(String key);

    @Query("SELECT * FROM settings")
    List<Setting> getAll();
}
