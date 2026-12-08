package com.borrowbox.app.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Student wishlist / bookmarked product entry (SRS FR-17).
 */
@Entity(tableName = "wishlist_items")
public class WishlistItem {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long userId;
    private long productId;
    private long createdAt;

    public WishlistItem() {
    }

    @Ignore
    public WishlistItem(long userId, long productId, long createdAt) {
        this.userId = userId;
        this.productId = productId;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
