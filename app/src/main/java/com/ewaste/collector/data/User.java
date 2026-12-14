package com.ewaste.collector.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** A registered user of the app. The password is never stored in plain text. */
@Entity(tableName = "users", indices = {@Index(value = "email", unique = true)})
public class User {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";

    @NonNull
    public String email = "";

    @NonNull
    public String phone = "";

    /** Random per-user salt (hex). */
    @NonNull
    public String salt = "";

    /** SHA-256(salt + password), hex encoded. */
    @NonNull
    public String passwordHash = "";
}
