package com.example.buttonreminders;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.List;
import java.util.Random;

/** Fires when an alarm goes off: shows the notification and sets up the next weekly alarm. */
public class AlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "reminders";

    @Override
    public void onReceive(Context c, Intent intent) {
        int id = intent.getIntExtra("id", -1);
        int slot = intent.getIntExtra("slot", -1);
        Item item = Store.get(c, id);
        if (item == null) return;

        show(c, item);

        if (item.mode == Item.WEEKLY && slot >= 0 && slot < 7) {
            Scheduler.scheduleDay(c, item, slot);
        } else if (item.mode == Item.TIMER) {
            item.mode = Item.NONE;
            Store.put(c, item);
        }
    }

    private void show(Context c, Item item) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.createNotificationChannel(
                new NotificationChannel(CHANNEL, "Reminders", NotificationManager.IMPORTANCE_HIGH));

        List<String> steps = item.steps();
        int step = -1;
        String text;
        if (steps.isEmpty()) {
            text = "Tap to open";
        } else if (item.randomize) {
            step = new Random().nextInt(steps.size());
            text = "Step " + (step + 1) + ": " + steps.get(step);
        } else {
            text = item.numberedText();
        }

        Intent open = new Intent(c, DetailActivity.class);
        open.putExtra("id", item.id);
        open.putExtra("step", step);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(
                c, item.id, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_reminder)
                .setColor(c.getColor(R.color.accent))
                .setContentTitle(item.emoji + " " + item.title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(tap)
                .setAutoCancel(true)
                .build();
        nm.notify(item.id, n);
    }
}
