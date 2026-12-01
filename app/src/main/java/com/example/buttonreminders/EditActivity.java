package com.example.buttonreminders;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** Create a new button or edit an existing one: look, steps, randomizer and reminder. */
public class EditActivity extends Activity {
    // Display order Mon..Sun, mapped to bit index (Sunday = 0).
    private static final int[] DAY_ORDER = {1, 2, 3, 4, 5, 6, 0};
    private static final String[] DAY_LETTERS = {"S", "M", "T", "W", "T", "F", "S"};
    private static final int[] QUICK_MINUTES = {5, 10, 15, 30, 60};

    private Item item;
    private EditText emojiField;
    private EditText titleField;
    private EditText instructionsField;
    private EditText minutesField;
    private Switch randomSwitch;
    private Switch seeAllSwitch;
    private RadioButton rbNone;
    private RadioButton rbTimer;
    private RadioButton rbWeekly;
    private LinearLayout timerPanel;
    private LinearLayout weeklyPanel;
    private final TextView[] dayChips = new TextView[7];
    private final boolean[] dayOn = new boolean[7];
    private Button timeButton;
    private int hour = 9;
    private int minute = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int id = getIntent().getIntExtra("id", -1);
        item = id > 0 ? Store.get(this, id) : null;
        if (item == null) item = new Item();

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        int side = Ui.dp(this, 18);
        root.setPadding(side, Ui.dp(this, 20), side, Ui.dp(this, 28));
        scroll.addView(root);
        setContentView(scroll);

        root.addView(Ui.text(this, item.id > 0 ? "Edit button" : "New button",
                28, R.color.text_primary, true), Ui.params(this, 0, 16));

        // ---- Look card ----
        LinearLayout look = Ui.card(this);
        look.addView(Ui.label(this, "LOOK"), Ui.params(this, 0, 8));
        LinearLayout lookRow = new LinearLayout(this);
        lookRow.setOrientation(LinearLayout.HORIZONTAL);
        emojiField = Ui.field(this, "✨", false);
        emojiField.setGravity(Gravity.CENTER);
        emojiField.setTextSize(28);
        lookRow.addView(emojiField, new LinearLayout.LayoutParams(Ui.dp(this, 84), Ui.dp(this, 66)));
        titleField = Ui.field(this, "Button name", false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, Ui.dp(this, 66), 1f);
        tp.leftMargin = Ui.dp(this, 10);
        lookRow.addView(titleField, tp);
        look.addView(lookRow, Ui.params(this, 0, 8));
        look.addView(Ui.text(this, "Tip: use your keyboard's emoji button for the emoji.",
                12.5f, R.color.text_secondary, false), Ui.params(this, 0, 0));
        root.addView(look, Ui.params(this, 0, 14));

        // ---- Instructions card ----
        LinearLayout ins = Ui.card(this);
        ins.addView(Ui.label(this, "INSTRUCTIONS"), Ui.params(this, 0, 4));
        ins.addView(Ui.text(this, "One step per line. They are numbered for you.",
                12.5f, R.color.text_secondary, false), Ui.params(this, 0, 8));
        instructionsField = Ui.field(this, "Breathe in slowly\nHold for four seconds\nBreathe out", true);
        ins.addView(instructionsField, Ui.params(this, 0, 8));
        randomSwitch = addSwitch(ins, "Randomizer: show one random step");
        seeAllSwitch = addSwitch(ins, "Offer a \"See all steps\" button");
        randomSwitch.setOnCheckedChangeListener((b, checked) -> updateSeeAllSwitch());
        root.addView(ins, Ui.params(this, 0, 14));

        // ---- Reminder card ----
        LinearLayout rem = Ui.card(this);
        rem.addView(Ui.label(this, "REMINDER NOTIFICATION"), Ui.params(this, 0, 6));
        RadioGroup group = new RadioGroup(this);
        group.setOrientation(RadioGroup.VERTICAL);
        rbNone = addRadio(group, "No reminder");
        rbTimer = addRadio(group, "Timer (once, minutes from now)");
        rbWeekly = addRadio(group, "Weekly schedule");
        rem.addView(group, Ui.params(this, 0, 8));

        timerPanel = new LinearLayout(this);
        timerPanel.setOrientation(LinearLayout.VERTICAL);
        minutesField = Ui.field(this, "Minutes from now", false);
        minutesField.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        timerPanel.addView(minutesField, Ui.params(this, 0, 10));
        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        for (int m : QUICK_MINUTES) {
            TextView chip = Ui.text(this, m + "m", 14, R.color.text_secondary, true);
            chip.setGravity(Gravity.CENTER);
            Ui.styleChip(this, chip, false);
            chip.setOnClickListener(v -> minutesField.setText(String.valueOf(m)));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(Ui.dp(this, 52), Ui.dp(this, 40));
            cp.rightMargin = Ui.dp(this, 8);
            quick.addView(chip, cp);
        }
        timerPanel.addView(quick, Ui.params(this, 0, 4));
        rem.addView(timerPanel, Ui.params(this, 0, 0));

        weeklyPanel = new LinearLayout(this);
        weeklyPanel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout daysRow = new LinearLayout(this);
        daysRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int n = 0; n < 7; n++) {
            final int d = DAY_ORDER[n];
            TextView chip = Ui.text(this, DAY_LETTERS[d], 14, R.color.text_secondary, true);
            chip.setGravity(Gravity.CENTER);
            Ui.styleChip(this, chip, false);
            chip.setOnClickListener(v -> {
                dayOn[d] = !dayOn[d];
                Ui.styleChip(this, dayChips[d], dayOn[d]);
            });
            dayChips[d] = chip;
            if (n > 0) {
                daysRow.addView(new Space(this), new LinearLayout.LayoutParams(0, 1, 1f));
            }
            daysRow.addView(chip, new LinearLayout.LayoutParams(Ui.dp(this, 36), Ui.dp(this, 36)));
        }
        weeklyPanel.addView(daysRow, Ui.params(this, 0, 12));
        timeButton = Ui.button(this, "", false);
        timeButton.setOnClickListener(v -> new TimePickerDialog(
                this,
                (view, h, m) -> {
                    hour = h;
                    minute = m;
                    updateTimeButton();
                },
                hour, minute, DateFormat.is24HourFormat(this)).show());
        weeklyPanel.addView(timeButton, Ui.params(this, 0, 0));
        rem.addView(weeklyPanel, Ui.params(this, 0, 0));
        root.addView(rem, Ui.params(this, 0, 18));

        // ---- Save / cancel ----
        Button save = Ui.button(this, "Save", true);
        save.setOnClickListener(v -> save());
        root.addView(save, Ui.params(this, 0, 10));
        Button cancel = Ui.button(this, "Cancel", false);
        cancel.setOnClickListener(v -> finish());
        root.addView(cancel, Ui.params(this, 0, 0));

        // ---- Fill in existing values ----
        emojiField.setText(item.emoji);
        titleField.setText(item.title);
        instructionsField.setText(item.instructions);
        randomSwitch.setChecked(item.randomize);
        seeAllSwitch.setChecked(item.allowSeeAll);
        hour = item.hour;
        minute = item.minute;
        for (int d = 0; d < 7; d++) {
            dayOn[d] = (item.days & (1 << d)) != 0;
            Ui.styleChip(this, dayChips[d], dayOn[d]);
        }
        if (item.mode == Item.TIMER) {
            rbTimer.setChecked(true);
            long left = item.timerAt - System.currentTimeMillis();
            if (left > 0) {
                minutesField.setText(String.valueOf((left + 59999) / 60000));
            }
        } else if (item.mode == Item.WEEKLY) {
            rbWeekly.setChecked(true);
        } else {
            rbNone.setChecked(true);
        }
        updateTimeButton();
        updatePanels();
        updateSeeAllSwitch();
        group.setOnCheckedChangeListener((g, checkedId) -> updatePanels());
    }

    private void updatePanels() {
        timerPanel.setVisibility(rbTimer.isChecked() ? View.VISIBLE : View.GONE);
        weeklyPanel.setVisibility(rbWeekly.isChecked() ? View.VISIBLE : View.GONE);
    }

    private void updateSeeAllSwitch() {
        boolean on = randomSwitch.isChecked();
        seeAllSwitch.setEnabled(on);
        seeAllSwitch.setAlpha(on ? 1f : 0.45f);
    }

    private void updateTimeButton() {
        timeButton.setText("⏰  " + Item.timeText(hour, minute));
    }

    private void save() {
        String title = titleField.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Give the button a name", Toast.LENGTH_SHORT).show();
            return;
        }
        String emoji = emojiField.getText().toString().trim();
        if (emoji.isEmpty()) emoji = "✨";

        int mode = rbTimer.isChecked() ? Item.TIMER : rbWeekly.isChecked() ? Item.WEEKLY : Item.NONE;
        long timerAt = 0;
        int days = 0;

        if (mode == Item.TIMER) {
            long minutes;
            try {
                minutes = Long.parseLong(minutesField.getText().toString().trim());
            } catch (NumberFormatException e) {
                minutes = 0;
            }
            if (minutes <= 0) {
                Toast.makeText(this, "Enter how many minutes to wait", Toast.LENGTH_SHORT).show();
                return;
            }
            timerAt = System.currentTimeMillis() + minutes * 60000L;
        } else if (mode == Item.WEEKLY) {
            for (int d = 0; d < 7; d++) {
                if (dayOn[d]) days |= (1 << d);
            }
            if (days == 0) {
                Toast.makeText(this, "Pick at least one day", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        item.emoji = emoji;
        item.title = title;
        item.instructions = instructionsField.getText().toString();
        item.randomize = randomSwitch.isChecked();
        item.allowSeeAll = seeAllSwitch.isChecked();
        item.mode = mode;
        item.timerAt = timerAt;
        item.days = days;
        item.hour = hour;
        item.minute = minute;

        Store.put(this, item);
        Scheduler.schedule(this, item);
        finish();
    }

    private Switch addSwitch(LinearLayout parent, String text) {
        Switch s = new Switch(this);
        s.setText(text);
        s.setTextSize(15);
        s.setTextColor(getColor(R.color.text_primary));
        s.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        parent.addView(s, Ui.params(this, 0, 0));
        return s;
    }

    private RadioButton addRadio(RadioGroup group, String text) {
        RadioButton r = new RadioButton(this);
        r.setText(text);
        r.setTextSize(16);
        r.setTextColor(getColor(R.color.text_primary));
        group.addView(r, new RadioGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return r;
    }
}
