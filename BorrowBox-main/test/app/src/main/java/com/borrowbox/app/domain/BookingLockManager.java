package com.borrowbox.app.domain;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Per-product ReentrantLock registry ensuring atomic rental booking and zero double-booking (SRS FR-20 / NFR-02).
 */
public final class BookingLockManager {

    private static final ConcurrentHashMap<Long, ReentrantLock> PRODUCT_LOCKS = new ConcurrentHashMap<>();

    private BookingLockManager() {
    }

    public static ReentrantLock getLock(long productId) {
        return PRODUCT_LOCKS.computeIfAbsent(productId, id -> new ReentrantLock(true));
    }
}
