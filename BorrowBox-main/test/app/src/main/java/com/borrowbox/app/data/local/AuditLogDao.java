package com.borrowbox.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.borrowbox.app.model.AuditLog;
import java.util.List;

@Dao
public interface AuditLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(AuditLog log);

    @Query("SELECT * FROM audit_logs WHERE userId = :userId ORDER BY timestamp DESC")
    LiveData<List<AuditLog>> getLogsForUserLive(long userId);

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 100")
    LiveData<List<AuditLog>> getRecentLogsLive();
}
