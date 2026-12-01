package com.example.buttonreminders;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Alarms are lost on reboot or app update, so set them all up again. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        for (Item item : Store.load(c)) {
            Scheduler.schedule(c, item);
        }
    }
}
