package com.example.creditcardexpensetracker.data;

public class Member {

    public long id;
    public String name;
    public boolean admin;
    public boolean active = true;

    public Member() {
    }

    public Member(long id, String name, boolean admin) {
        this.id = id;
        this.name = name;
        this.admin = admin;
    }
}
