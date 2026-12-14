package com.ewaste.collector.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RequestDao {

    @Insert
    long insert(PickupRequest request);

    @Query("SELECT * FROM pickup_requests WHERE id = :id LIMIT 1")
    PickupRequest findById(long id);

    @Query("SELECT r.id AS requestId, i.name AS itemName, i.category AS category, "
            + "i.quantity AS quantity, r.address AS address, r.pickupDate AS pickupDate, "
            + "r.timeSlot AS timeSlot, r.status AS status, r.createdAt AS createdAt "
            + "FROM pickup_requests r INNER JOIN ewaste_items i ON r.itemId = i.id "
            + "WHERE r.userId = :userId ORDER BY r.createdAt DESC")
    List<RequestDetail> getDetailsByUser(long userId);

    @Query("SELECT COUNT(*) FROM pickup_requests WHERE userId = :userId AND status = :status")
    int countByUserAndStatus(long userId, String status);

    @Query("UPDATE pickup_requests SET status = :status WHERE id = :id")
    int updateStatus(long id, String status);
}
