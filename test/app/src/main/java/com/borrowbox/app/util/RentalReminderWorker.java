package com.borrowbox.app.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.borrowbox.app.BorrowBoxApp;
import com.borrowbox.app.R;
import com.borrowbox.app.data.local.AppDatabase;
import com.borrowbox.app.data.local.SessionManager;
import com.borrowbox.app.model.NotificationModel;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Background WorkManager worker for 15-min, 5-min, and overdue rental reminders (SRS FR-29 / FR-45).
 */
public class RentalReminderWorker extends Worker {

    public static final String KEY_RENTAL_ID = "rental_id";
    public static final String KEY_REMINDER_TYPE = "reminder_type";
    public static final String TYPE_15M = "15M";
    public static final String TYPE_5M = "5M";
    public static final String TYPE_OVERDUE = "OVERDUE";

    public RentalReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        SessionManager sessionManager = new SessionManager(ctx);
        if (!sessionManager.isNotificationsEnabled()) {
            return Result.success();
        }

        long rentalId = getInputData().getLong(KEY_RENTAL_ID, 0L);
        String type = getInputData().getString(KEY_REMINDER_TYPE);

        String title;
        String body;
        if (TYPE_5M.equals(type)) {
            title = "Rental ending in 5 minutes";
            body = "Rental #" + rentalId + " expires in 5 minutes. Please prepare for return scan.";
        } else if (TYPE_OVERDUE.equals(type)) {
            title = ctx.getString(R.string.notif_reminder_0m_title);
            body = "Rental #" + rentalId + " is now overdue. Late fees apply per BorrowBox policy.";
        } else {
            title = ctx.getString(R.string.notif_reminder_15m_title);
            body = ctx.getString(R.string.notif_reminder_15m_msg);
        }

        // Persist in-app notification record
        try {
            NotificationModel model = new NotificationModel(
                    "NOTIF_" + UUID.randomUUID().toString().substring(0, 8),
                    sessionManager.getLoggedInUserId(),
                    title,
                    body,
                    NotificationModel.DEEP_LINK_RENTAL_DETAILS,
                    false,
                    System.currentTimeMillis()
            );
            AppDatabase.getInstance(ctx).notificationDao().insert(model);
        } catch (Exception ignored) {}

        // Fire OS notification if permitted
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, BorrowBoxApp.CHANNEL_REMINDERS)
                    .setSmallIcon(R.drawable.ic_bell)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);
            NotificationManagerCompat.from(ctx).notify((int) (rentalId * 10 + (TYPE_5M.equals(type) ? 2 : TYPE_OVERDUE.equals(type) ? 3 : 1)), builder.build());
        }

        return Result.success();
    }

    public static void scheduleReminders(@NonNull Context context, long rentalId, long durationMillis) {
        WorkManager wm = WorkManager.getInstance(context.getApplicationContext());
        long delay15m = durationMillis - (15 * 60 * 1000L);
        long delay5m = durationMillis - (5 * 60 * 1000L);

        if (delay15m > 0) {
            enqueue(wm, rentalId, TYPE_15M, delay15m);
        }
        if (delay5m > 0) {
            enqueue(wm, rentalId, TYPE_5M, delay5m);
        }
        if (durationMillis > 0) {
            enqueue(wm, rentalId, TYPE_OVERDUE, durationMillis);
        }
    }

    private static void enqueue(WorkManager wm, long rentalId, String type, long delayMillis) {
        Data data = new Data.Builder()
                .putLong(KEY_RENTAL_ID, rentalId)
                .putString(KEY_REMINDER_TYPE, type)
                .build();
        OneTimeWorkRequest req = new OneTimeWorkRequest.Builder(RentalReminderWorker.class)
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("rental_reminder_" + rentalId)
                .build();
        wm.enqueue(req);
    }
}
