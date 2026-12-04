package com.borrowbox.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.borrowbox.app.model.EmergencyRequest;
import java.util.List;

@Dao
public interface EmergencyRequestDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(EmergencyRequest request);

    @Query("SELECT * FROM emergency_requests WHERE status = 'OPEN' AND expiresAt > :now ORDER BY createdAt DESC")
    LiveData<List<EmergencyRequest>> getActiveSosRequestsLive(long now);

    @Query("UPDATE emergency_requests SET status = 'EXPIRED' WHERE status = 'OPEN' AND expiresAt <= :now")
    void expireOldSosRequests(long now);

    @Query("UPDATE emergency_requests SET status = 'ACCEPTED', acceptedByOwnerId = :ownerId, productId = :productId WHERE id = :sosId AND status = 'OPEN'")
    void acceptSosRequest(long sosId, long ownerId, long productId);
}
