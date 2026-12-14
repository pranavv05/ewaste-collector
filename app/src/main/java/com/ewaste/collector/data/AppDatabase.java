package com.ewaste.collector.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/** Room database: local storage for users, e-waste items and pickup requests. */
@Database(
        entities = {User.class, EWasteItem.class, PickupRequest.class},
        version = 1,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();

    public abstract ItemDao itemDao();

    public abstract RequestDao requestDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "ewaste.db").build();
                }
            }
        }
        return instance;
    }
}
