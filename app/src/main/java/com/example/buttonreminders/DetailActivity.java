package com.example.buttonreminders;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;
import java.util.Random;

/** The page that opens when a button is tapped: ordered steps, or one random step. */
public class DetailActivity extends Activity {
    private int id;
    private Item item;
    private LinearLayout content;
    private int current = -1;       // index of the random step being shown
    private boolean showAll = false;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        id = getIntent().getIntExtra("id", -1);
        if (savedInstanceState != null) {
            current = savedInstanceState.getInt("current", -1);
            showAll = savedInstanceState.getBoolean("showAll", false);
        } else {
            current = getIntent().getIntExtra("step", -1);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setClipChildren(false);
        content.setClipToPadding(false);
        int side = Ui.dp(this, 18);
        content.setPadding(side, Ui.dp(this, 20), side, Ui.dp(this, 24));
        scroll.addView(content);
        setContentView(scroll);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("current", current);
        out.putBoolean("showAll", showAll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        item = Store.get(this, id);
        if (item == null) {
            finish();
            return;
        }
        render();
    }

    private int pickRandom(int size, int avoid) {
        if (size <= 1) return 0;
        int n;
        do {
            n = random.nextInt(size);
        } while (n == avoid);
        return n;
    }

    private void render() {
        content.removeAllViews();
        List<String> steps = item.steps();

        content.addView(
                Ui.wrench(this, item.emoji, item.title, item.describeReminder(), 88, 64, 38, 20),
                Ui.params(this, 4, 22));

        LinearLayout card = Ui.card(this);
        boolean random = item.randomize && !steps.isEmpty();
        card.addView(Ui.label(this, random ? "RANDOM STEP" : "STEPS"), Ui.params(this, 0, 8));

        if (steps.isEmpty()) {
            card.addView(Ui.text(this, "No instructions yet. Tap Edit to add some.",
                    16, R.color.text_secondary, false), Ui.params(this, 0, 4));
        } else if (random) {
            if (current < 0 || current >= steps.size()) {
                current = pickRandom(steps.size(), -1);
            }
            if (showAll) {
                for (int i = 0; i < steps.size(); i++) {
                    card.addView(Ui.stepRow(this, i + 1, steps.get(i), i == current));
                }
            } else {
                card.addView(Ui.text(this, "Step " + (current + 1) + " of " + steps.size(),
                        14, R.color.accent, true), Ui.params(this, 0, 6));
                TextView big = Ui.text(this, steps.get(current), 22, R.color.text_primary, false);
                big.setLineSpacing(0f, 1.15f);
                card.addView(big, Ui.params(this, 0, 6));
            }
        } else {
            for (int i = 0; i < steps.size(); i++) {
                card.addView(Ui.stepRow(this, i + 1, steps.get(i), false));
            }
        }
        content.addView(card, Ui.params(this, 0, 14));

        if (random) {
            Button another = Ui.button(this, "🎲  Another random step", true);
            another.setOnClickListener(v -> {
                current = pickRandom(steps.size(), current);
                render();
            });
            content.addView(another, Ui.params(this, 0, 10));

            if (item.allowSeeAll) {
                Button all = Ui.button(this, showAll ? "Show one at a time" : "See all steps", false);
                all.setOnClickListener(v -> {
                    showAll = !showAll;
                    render();
                });
                content.addView(all, Ui.params(this, 0, 10));
            }
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);

        Button edit = Ui.button(this, "Edit", false);
        edit.setOnClickListener(v -> {
            Intent i = new Intent(this, EditActivity.class);
            i.putExtra("id", id);
            startActivity(i);
        });
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ep.rightMargin = Ui.dp(this, 6);
        actions.addView(edit, ep);

        Button delete = Ui.button(this, "Delete", false);
        delete.setTextColor(getColor(R.color.danger));
        delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete this button?")
                .setPositiveButton("Delete", (d, w) -> {
                    Scheduler.cancel(this, id);
                    Store.remove(this, id);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show());
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(0,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dp.leftMargin = Ui.dp(this, 6);
        actions.addView(delete, dp);

        content.addView(actions, Ui.params(this, 8, 0));
    }
}
