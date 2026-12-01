package com.example.buttonreminders;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** Home screen: one wrench-style button per item, plus a button to add more. */
public class MainActivity extends Activity {
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setClipChildren(false);
        list.setClipToPadding(false);
        int side = Ui.dp(this, 18);
        list.setPadding(side, Ui.dp(this, 24), side, Ui.dp(this, 12));
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout bar = new FrameLayout(this);
        bar.setPadding(side, Ui.dp(this, 8), side, Ui.dp(this, 16));
        Button add = Ui.button(this, "+  New button", true);
        add.setOnClickListener(v -> startActivity(new Intent(this, EditActivity.class)));
        bar.addView(add, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        list.removeAllViews();

        list.addView(Ui.text(this, "Button Reminders", 30, R.color.text_primary, true),
                Ui.params(this, 0, 2));
        list.addView(Ui.text(this, "Tap a button to open its steps.", 15, R.color.text_secondary, false),
                Ui.params(this, 0, 22));

        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (!am.canScheduleExactAlarms()) {
                LinearLayout card = Ui.card(this);
                card.addView(Ui.text(this,
                        "Reminders may arrive a few minutes late until you allow exact alarms.",
                        14, R.color.text_primary, false), Ui.params(this, 0, 10));
                Button allow = Ui.button(this, "Allow exact alarms", false);
                allow.setOnClickListener(v -> startActivity(new Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName()))));
                card.addView(allow, Ui.params(this, 0, 0));
                list.addView(card, Ui.params(this, 0, 18));
            }
        }

        List<Item> items = Store.load(this);
        if (items.isEmpty()) {
            LinearLayout card = Ui.card(this);
            TextView icon = Ui.text(this, "🌿", 40, R.color.text_primary, false);
            icon.setGravity(android.view.Gravity.CENTER);
            card.addView(icon, Ui.params(this, 4, 6));
            TextView t = Ui.text(this,
                    "Nothing here yet.\nTap \"New button\" below to make your first one.",
                    16, R.color.text_secondary, false);
            t.setGravity(android.view.Gravity.CENTER);
            card.addView(t, Ui.params(this, 0, 4));
            list.addView(card, Ui.params(this, 0, 0));
        }

        for (Item item : items) {
            int count = item.steps().size();
            String sub = item.randomize
                    ? "🎲 Random step"
                    : count + (count == 1 ? " step" : " steps");
            if (item.mode != Item.NONE) {
                sub += "  ·  " + item.describeReminder();
            }
            FrameLayout row = Ui.wrench(this, item.emoji, item.title, sub, 72, 56, 30, 17);
            row.setOnClickListener(v -> {
                Intent i = new Intent(this, DetailActivity.class);
                i.putExtra("id", item.id);
                startActivity(i);
            });
            list.addView(row, Ui.params(this, 0, 16));
        }
    }
}
