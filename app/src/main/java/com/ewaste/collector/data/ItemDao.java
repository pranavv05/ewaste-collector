package com.ewaste.collector.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ItemDao {

    @Insert
    long insert(EWasteItem item);

    @Query("SELECT * FROM ewaste_items WHERE id = :id LIMIT 1")
    EWasteItem findById(long id);

    @Query("SELECT * FROM ewaste_items WHERE userId = :userId ORDER BY dateAdded DESC")
    List<EWasteItem> getByUser(long userId);

    /** Items of a user together with how many live (non-cancelled) requests each has. */
    @Query("SELECT i.*, "
            + "(SELECT COUNT(*) FROM pickup_requests r "
            + "WHERE r.itemId = i.id AND r.status != 'Cancelled') AS activeRequests "
            + "FROM ewaste_items i WHERE i.userId = :userId ORDER BY i.dateAdded DESC")
    List<ItemWithRequestCount> getByUserWithRequestCount(long userId);

    @Query("SELECT COUNT(*) FROM ewaste_items WHERE userId = :userId")
    int countByUser(long userId);

    @Query("DELETE FROM ewaste_items WHERE id = :id")
    void deleteById(long id);
}
