package com.ewaste.collector.data;

import androidx.room.Embedded;

/** An item plus the number of its non-cancelled pickup requests (query result). */
public class ItemWithRequestCount {

    @Embedded
    public EWasteItem item;

    public int activeRequests;
}
