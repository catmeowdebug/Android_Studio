package recievers;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.firstapp.rusty_java.R;
import com.firstapp.rusty_java.ReminderDetailsActivity;

import data.ReminderDao;
import data.ReminderDatabase;
import models.Reminder;
import utils.NotificationHelper;
import utils.QuoteGenerator;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String TAG = "AlarmReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Alarm received!");

        // Extract reminder data from intent
        int reminderId = intent.getIntExtra(NotificationHelper.EXTRA_REMINDER_ID, -1);
        String title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE);
        String url = intent.getStringExtra(NotificationHelper.EXTRA_URL);

        if (reminderId == -1 || title == null) {
            Log.e(TAG, "Invalid reminder data in intent");
            return;
        }

        // Get a random motivational quote
        String quote = QuoteGenerator.getRandomQuote();
        String notificationText = title + "\n" + quote;

        // Create intent for when notification is tapped
        Intent detailsIntent = new Intent(context, ReminderDetailsActivity.class);
        detailsIntent.putExtra(ReminderDetailsActivity.EXTRA_REMINDER_ID, reminderId);
        detailsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                reminderId,
                detailsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Reminder: " + title)
                .setContentText(notificationText)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(notificationText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER);

        // Add URL action if available
        if (url != null && !url.isEmpty()) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            PendingIntent urlPendingIntent = PendingIntent.getActivity(
                    context,
                    reminderId + 1000, // Different request code to avoid conflict
                    browserIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            builder.addAction(
                    R.drawable.ic_open_in_browser,
                    context.getString(R.string.open_url),
                    urlPendingIntent
            );
        }

        // Show the notification
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(reminderId, builder.build());

        // Update the reminder in database (optional - mark as notified)
        updateReminderStatus(context, reminderId);
    }

    private void updateReminderStatus(Context context, int reminderId) {
        new Thread(() -> {
            ReminderDatabase database = ReminderDatabase.getDatabase(context);
            ReminderDao dao = database.reminderDao();
            Reminder reminder = dao.getReminderByIdSync(reminderId);
            if (reminder != null) {
                reminder.setNotified(true);
                dao.update(reminder);
            }
        }).start();
    }
}