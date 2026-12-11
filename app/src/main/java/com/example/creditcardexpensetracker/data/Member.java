package com.example.creditcardexpensetracker.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "members")
public class Member {

    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public boolean admin;
    public boolean active = true;

    public Member() {
    }

    @Ignore
    public Member(long id, String name, boolean admin) {
        this.id = id;
        this.name = name;
        this.admin = admin;
    }
}
