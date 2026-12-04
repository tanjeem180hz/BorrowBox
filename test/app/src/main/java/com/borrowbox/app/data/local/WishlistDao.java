package com.borrowbox.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.borrowbox.app.model.WishlistItem;
import java.util.List;

@Dao
public interface WishlistDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(WishlistItem item);

    @Query("DELETE FROM wishlist_items WHERE userId = :userId AND productId = :productId")
    void remove(long userId, long productId);

    @Query("SELECT productId FROM wishlist_items WHERE userId = :userId")
    LiveData<List<Long>> getBookmarkedProductIdsLive(long userId);

    @Query("SELECT COUNT(*) FROM wishlist_items WHERE userId = :userId AND productId = :productId")
    int isBookmarkedSync(long userId, long productId);

    @Query("SELECT COUNT(*) FROM wishlist_items WHERE userId = :userId AND productId = :productId")
    LiveData<Integer> isBookmarkedLive(long userId, long productId);
}
