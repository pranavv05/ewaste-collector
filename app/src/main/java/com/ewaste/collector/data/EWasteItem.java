package com.ewaste.collector.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** One e-waste item registered by a user (phone, battery, computer, appliance...). */
@Entity(
        tableName = "ewaste_items",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("userId")})
public class EWasteItem {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;

    @NonNull
    public String category = "";

    @NonNull
    public String name = "";

    public int quantity;

    @NonNull
    public String condition = "";

    @NonNull
    public String notes = "";

    /** Epoch millis when the item was registered. */
    public long dateAdded;
}
