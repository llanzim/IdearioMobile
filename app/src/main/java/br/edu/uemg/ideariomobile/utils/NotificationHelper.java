package br.edu.uemg.ideariomobile.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

import br.edu.uemg.ideariomobile.MainActivity;
import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.ui.IdeaDetailActivity;

public final class NotificationHelper {

    public static final String CHANNEL_ID = "canal_lembretes";
    private static final String CHANNEL_NAME = "Lembretes de Ideias";
    private static final String CHANNEL_DESC = "Notificações de lembrete para revisar suas ideias no Ideário.";

    private NotificationHelper() {
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static boolean sendReminder(Context context, IdeaModel idea) {
        if (context == null || idea == null || idea.getId() <= 0) {
            return false;
        }

        createChannel(context);

        Intent mainIntent = new Intent(context, MainActivity.class);
        Intent detailIntent = new Intent(context, IdeaDetailActivity.class);
        detailIntent.putExtra(IdeaDetailActivity.EXTRA_IDEA_ID, idea.getId());

        TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
        stackBuilder.addNextIntent(mainIntent);
        stackBuilder.addNextIntent(detailIntent);

        int requestCode = (int) (idea.getId() % Integer.MAX_VALUE);
        PendingIntent pendingIntent = stackBuilder.getPendingIntent(
                requestCode,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        String title = "Lembrete: " + idea.getTitle();
        String description = idea.getDescription() != null ? idea.getDescription() : "";
        String subtext = idea.getCategoryName() != null ? idea.getCategoryName() : "Ideário";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_ideario)
                .setColor(ContextCompat.getColor(context, R.color.accent_violet))
                .setContentTitle(title)
                .setContentText(description)
                .setSubText(subtext)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(description))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return false;
        }
        manager.notify(requestCode, builder.build());
        return true;
    }

    public static boolean scheduleReminder(Context context, IdeaModel idea, long triggerAtMillis) {
        if (context == null || idea == null || idea.getId() <= 0) {
            return false;
        }

        createChannel(context);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return false;
        }

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(ReminderReceiver.EXTRA_IDEA_ID, idea.getId());

        int requestCode = (int) ((idea.getId() + 10000L) % Integer.MAX_VALUE);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}