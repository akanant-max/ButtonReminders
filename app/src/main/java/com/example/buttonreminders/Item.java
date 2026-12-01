package com.example.buttonreminders;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/** One emoji button: its text, its ordered steps, and its optional reminder. */
public class Item {
    public static final int NONE = 0;
    public static final int TIMER = 1;
    public static final int WEEKLY = 2;

    public int id;
    public String emoji = "";
    public String title = "";
    /** One step per line. Numbering is added by the app. */
    public String instructions = "";

    /** When true, the page shows one random step instead of the whole list. */
    public boolean randomize = false;
    /** When randomize is on: whether the "See all steps" button is offered. */
    public boolean allowSeeAll = true;

    public int mode = NONE;
    public long timerAt;      // epoch millis, used when mode == TIMER
    public int days;          // bitmask, bit 0 = Sunday ... bit 6 = Saturday (WEEKLY)
    public int hour = 9;      // WEEKLY time of day
    public int minute = 0;

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("id", id);
            o.put("emoji", emoji);
            o.put("title", title);
            o.put("instructions", instructions);
            o.put("randomize", randomize);
            o.put("allowSeeAll", allowSeeAll);
            o.put("mode", mode);
            o.put("timerAt", timerAt);
            o.put("days", days);
            o.put("hour", hour);
            o.put("minute", minute);
        } catch (JSONException ignored) {
        }
        return o;
    }

    public static Item fromJson(JSONObject o) {
        Item i = new Item();
        i.id = o.optInt("id");
        i.emoji = o.optString("emoji");
        i.title = o.optString("title");
        i.instructions = o.optString("instructions");
        i.randomize = o.optBoolean("randomize", false);
        i.allowSeeAll = o.optBoolean("allowSeeAll", true);
        i.mode = o.optInt("mode");
        i.timerAt = o.optLong("timerAt");
        i.days = o.optInt("days");
        i.hour = o.optInt("hour", 9);
        i.minute = o.optInt("minute", 0);
        return i;
    }

    /** The steps, one per non-empty line, with any "1." or "-" the user typed removed. */
    public List<String> steps() {
        List<String> out = new ArrayList<>();
        for (String line : instructions.split("\\r?\\n")) {
            String t = line.trim().replaceFirst("^(\\d+[.)]|[-*•])\\s*", "");
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /** All steps as a numbered text block, used in notifications. */
    public String numberedText() {
        StringBuilder sb = new StringBuilder();
        List<String> steps = steps();
        for (int i = 0; i < steps.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(i + 1).append(". ").append(steps.get(i));
        }
        return sb.toString();
    }

    public static String timeText(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        return DateFormat.getTimeInstance(DateFormat.SHORT).format(cal.getTime());
    }

    public String describeReminder() {
        if (mode == TIMER) {
            if (timerAt <= System.currentTimeMillis()) {
                return "Timer finished";
            }
            return "Reminder at " + DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(timerAt));
        }
        if (mode == WEEKLY) {
            String[] names = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            StringBuilder sb = new StringBuilder();
            for (int d = 0; d < 7; d++) {
                if ((days & (1 << d)) != 0) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(names[d]);
                }
            }
            return "Every " + sb + " at " + timeText(hour, minute);
        }
        return "No reminder";
    }
}
