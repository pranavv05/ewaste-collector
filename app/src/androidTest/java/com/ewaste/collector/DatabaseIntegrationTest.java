package com.ewaste.collector;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.ewaste.collector.data.AppDatabase;
import com.ewaste.collector.data.EWasteItem;
import com.ewaste.collector.data.ItemWithRequestCount;
import com.ewaste.collector.data.PickupRequest;
import com.ewaste.collector.data.RequestDetail;
import com.ewaste.collector.data.User;
import com.ewaste.collector.util.PasswordHasher;
import com.ewaste.collector.util.StatusFlow;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/** Integration tests: DAOs + Room + SQLite working together (in-memory database). */
@RunWith(AndroidJUnit4.class)
public class DatabaseIntegrationTest {

    private AppDatabase db;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
    }

    @After
    public void closeDb() {
        db.close();
    }

    private long newUser(String email) {
        User u = new User();
        u.name = "Test User";
        u.email = email;
        u.phone = "9876543210";
        u.salt = PasswordHasher.generateSalt();
        u.passwordHash = PasswordHasher.hash("pass123", u.salt);
        return db.userDao().insert(u);
    }

    private long newItem(long userId, String name) {
        EWasteItem i = new EWasteItem();
        i.userId = userId;
        i.category = "Mobile Phone";
        i.name = name;
        i.quantity = 2;
        i.condition = "Working";
        i.dateAdded = System.currentTimeMillis();
        return db.itemDao().insert(i);
    }

    private long newRequest(long userId, long itemId) {
        PickupRequest r = new PickupRequest();
        r.userId = userId;
        r.itemId = itemId;
        r.address = "12, MG Road, Bengaluru";
        r.contactPhone = "9876543210";
        r.pickupDate = "2026-12-20";
        r.timeSlot = "9:00 AM - 12:00 PM";
        r.status = StatusFlow.PENDING;
        r.createdAt = System.currentTimeMillis();
        return db.requestDao().insert(r);
    }

    @Test
    public void it01_registerThenLoginLookupVerifiesPassword() {
        long id = newUser("a@example.com");
        User found = db.userDao().findByEmail("a@example.com");
        assertNotNull(found);
        assertEquals(id, found.id);
        assertTrue(PasswordHasher.verify("pass123", found.salt, found.passwordHash));
        assertNull(db.userDao().findByEmail("missing@example.com"));
    }

    @Test
    public void it02_duplicateEmailIsRejected() {
        newUser("dup@example.com");
        try {
            newUser("dup@example.com");
            fail("Expected SQLiteConstraintException");
        } catch (SQLiteConstraintException expected) {
            // ok
        }
    }

    @Test
    public void it03_itemIsStoredAndReadBack() {
        long uid = newUser("b@example.com");
        long iid = newItem(uid, "Redmi Note 8");
        EWasteItem item = db.itemDao().findById(iid);
        assertEquals("Redmi Note 8", item.name);
        assertEquals(2, item.quantity);
        assertEquals(1, db.itemDao().countByUser(uid));
    }

    @Test
    public void it04_itemsAreIsolatedPerUser() {
        long u1 = newUser("u1@example.com");
        long u2 = newUser("u2@example.com");
        newItem(u1, "Laptop");
        newItem(u2, "Battery");
        newItem(u2, "Charger");
        assertEquals(1, db.itemDao().getByUser(u1).size());
        assertEquals(2, db.itemDao().getByUser(u2).size());
    }

    @Test
    public void it05_pickupRequestCreatedWithPendingStatusAndJoinedWithItem() {
        long uid = newUser("c@example.com");
        long iid = newItem(uid, "Old Laptop");
        long rid = newRequest(uid, iid);

        List<RequestDetail> details = db.requestDao().getDetailsByUser(uid);
        assertEquals(1, details.size());
        RequestDetail d = details.get(0);
        assertEquals(rid, d.requestId);
        assertEquals("Old Laptop", d.itemName);
        assertEquals(StatusFlow.PENDING, d.status);
    }

    @Test
    public void it06_statusCanBeTrackedThroughWholeLifecycle() {
        long uid = newUser("d@example.com");
        long rid = newRequest(uid, newItem(uid, "Tablet"));

        String status = StatusFlow.PENDING;
        while (StatusFlow.next(status) != null) {
            status = StatusFlow.next(status);
            assertEquals(1, db.requestDao().updateStatus(rid, status));
            assertEquals(status, db.requestDao().findById(rid).status);
        }
        assertEquals(StatusFlow.COLLECTED, db.requestDao().findById(rid).status);
    }

    @Test
    public void it07_cancelledRequestFreesTheItemForANewRequest() {
        long uid = newUser("e@example.com");
        long iid = newItem(uid, "Speaker");
        long rid = newRequest(uid, iid);

        ItemWithRequestCount row = db.itemDao().getByUserWithRequestCount(uid).get(0);
        assertEquals(1, row.activeRequests);

        db.requestDao().updateStatus(rid, StatusFlow.CANCELLED);
        row = db.itemDao().getByUserWithRequestCount(uid).get(0);
        assertEquals(0, row.activeRequests);
    }

    @Test
    public void it08_deletingItemCascadesToItsRequests() {
        long uid = newUser("f@example.com");
        long iid = newItem(uid, "Printer");
        long rid = newRequest(uid, iid);

        db.itemDao().deleteById(iid);
        assertNull(db.itemDao().findById(iid));
        assertNull(db.requestDao().findById(rid));
    }

    @Test
    public void it09_requestCountByStatus() {
        long uid = newUser("g@example.com");
        newRequest(uid, newItem(uid, "A"));
        long r2 = newRequest(uid, newItem(uid, "B"));
        db.requestDao().updateStatus(r2, StatusFlow.SCHEDULED);
        assertEquals(1, db.requestDao().countByUserAndStatus(uid, StatusFlow.PENDING));
        assertEquals(1, db.requestDao().countByUserAndStatus(uid, StatusFlow.SCHEDULED));
    }
}
