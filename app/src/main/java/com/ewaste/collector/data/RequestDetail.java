package com.ewaste.collector.data;

/** A pickup request joined with its item (query result for the tracking screen). */
public class RequestDetail {

    public long requestId;
    public String itemName;
    public String category;
    public int quantity;
    public String address;
    public String pickupDate;
    public String timeSlot;
    public String status;
    public long createdAt;
}
