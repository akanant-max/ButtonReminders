package com.example.buttonreminders;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

/**
 * Sets and cancels alarms. Each item uses up to 8 alarm slots:
 * slots 0-6 are the weekly days (0 = Sunday), slot 7 is the one-time timer.
 */
public class Scheduler {
    private static final int TIMER_SLOT = 7;

    private static PendingIntent pending(Context c, int id, int slot, int flag) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.putExtra("id", id);
        i.putExtra("slot", slot);
        return PendingIntent.getBroadcast(c, id * 8 + slot, i, PendingIntent.FLAG_IMMUTABLE | flag);
    }

    public static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        for (int slot = 0; slot <= TIMER_SLOT; slot++) {
            PendingIntent p = pending(c, id, slot, PendingIntent.FLAG_NO_CREATE);
            if (p != null) {
                am.cancel(p);
                p.cancel();
            }
        }
    }

    /** Cancels any old alarms for the item, then sets the ones its current settings call for. */
    public static void schedule(Context c, Item item) {
        cancel(c, item.id);
        if (item.mode == Item.TIMER) {
            if (item.timerAt > System.currentTimeMillis()) {
                set(c, item.timerAt, pending(c, item.id, TIMER_SLOT, PendingIntent.FLAG_UPDATE_CURRENT));
            }
        } else if (item.mode == Item.WEEKLY) {
            for (int d = 0; d < 7; d++) {
                scheduleDay(c, item, d);
            }
        }
    }

    /** Sets the next alarm for one weekday (0 = Sunday), if that day is selected. */
    public static void scheduleDay(Context c, Item item, int d) {
        if ((item.days & (1 << d)) == 0) return;
        long when = nextOccurrence(d, item.hour, item.minute);
        set(c, when, pending(c, item.id, d, PendingIntent.FLAG_UPDATE_CURRENT));
    }

    private static long nextOccurrence(int dayIndex, int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        int today = cal.get(Calendar.DAY_OF_WEEK) - 1;
        int ahead = (dayIndex - today + 7) % 7;
        cal.add(Calendar.DAY_OF_YEAR, ahead);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 7);
        }
        return cal.getTimeInMillis();
    }

    private static void set(Context c, long when, PendingIntent p) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        boolean exactAllowed = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
        if (exactAllowed) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
        }
    }
}
