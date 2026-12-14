package com.ewaste.collector.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** A request to collect one registered e-waste item. */
@Entity(
        tableName = "pickup_requests",
        foreignKeys = {
                @ForeignKey(entity = User.class, parentColumns = "id",
                        childColumns = "userId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = EWasteItem.class, parentColumns = "id",
                        childColumns = "itemId", onDelete = ForeignKey.CASCADE)
        },
        indices = {@Index("userId"), @Index("itemId")})
public class PickupRequest {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;

    public long itemId;

    @NonNull
    public String address = "";

    @NonNull
    public String contactPhone = "";

    /** Pickup date as yyyy-MM-dd. */
    @NonNull
    public String pickupDate = "";

    @NonNull
    public String timeSlot = "";

    /** One of the constants in {@link com.ewaste.collector.util.StatusFlow}. */
    @NonNull
    public String status = "";

    public long createdAt;
}
