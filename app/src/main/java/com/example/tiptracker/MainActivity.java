package com.example.tiptracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

/**
 * Home / Dashboard screen.
 * Shows this week's earnings, the weekly goal, quick stats, the last shift,
 * and buttons to the other screens.
 */
public class MainActivity extends AppCompatActivity {

    private ShiftDbHelper db;
    private TextView tvGreeting, tvWeekTotal, tvWeekShifts, tvGoal,
            tvStatHourly, tvStatTipPct, tvStatTips, tvLastShift, tvLastShiftDetails;
    private LinearProgressIndicator progressGoal;
    private Button btnSetGoal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        Utils.applySystemBarPadding(findViewById(R.id.main));

        db = new ShiftDbHelper(this);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvWeekTotal = findViewById(R.id.tvWeekTotal);
        tvWeekShifts = findViewById(R.id.tvWeekShifts);
        tvGoal = findViewById(R.id.tvGoal);
        progressGoal = findViewById(R.id.progressGoal);
        btnSetGoal = findViewById(R.id.btnSetGoal);
        tvStatHourly = findViewById(R.id.tvStatHourly);
        tvStatTipPct = findViewById(R.id.tvStatTipPct);
        tvStatTips = findViewById(R.id.tvStatTips);
        tvLastShift = findViewById(R.id.tvLastShift);
        tvLastShiftDetails = findViewById(R.id.tvLastShiftDetails);

        findViewById(R.id.btnAddShift).setOnClickListener(v ->
                startActivity(new Intent(this, AddShiftActivity.class)));
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnSummary).setOnClickListener(v ->
                startActivity(new Intent(this, SummaryActivity.class)));
        btnSetGoal.setOnClickListener(v -> showGoalDialog());
    }

    /** Runs every time the screen comes back, so numbers stay up to date. */
    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        tvGreeting.setText(Utils.greeting());

        String[] week = Utils.thisWeek();
        ShiftSummary sum = ShiftSummary.from(db.getShiftsBetween(week[0], week[1]));
        tvWeekTotal.setText(Utils.money(sum.totalEarnings));
        tvWeekShifts.setText(sum.shiftCount + (sum.shiftCount == 1 ? " shift" : " shifts")
                + " · " + Utils.hours(sum.totalHours) + " hrs");

        // Weekly goal
        double goal = Utils.getWeeklyGoal(this);
        if (goal > 0) {
            int pct = (int) Math.min(100, Math.round(sum.totalEarnings / goal * 100));
            progressGoal.setVisibility(View.VISIBLE);
            progressGoal.setProgressCompat(pct, true);
            if (sum.totalEarnings >= goal) {
                tvGoal.setText("Goal reached! 🎉  " + Utils.money(goal));
            } else {
                tvGoal.setText(Utils.money(goal - sum.totalEarnings) + " to go · Goal "
                        + Utils.money(goal) + " (" + pct + "%)");
            }
            btnSetGoal.setText("Edit goal");
        } else {
            progressGoal.setVisibility(View.GONE);
            tvGoal.setText("Set a weekly goal to track your progress");
            btnSetGoal.setText("Set goal");
        }

        // Quick stats
        tvStatHourly.setText(Utils.money(sum.avgPerHour()));
        tvStatTipPct.setText(sum.hasTipPercent() ? Utils.percent(sum.avgTipPercent()) : "—");
        tvStatTips.setText(Utils.money(sum.totalNetTips));

        // Last shift
        List<Shift> all = db.getAllShifts();
        if (all.isEmpty()) {
            tvLastShift.setText("No shifts yet");
            tvLastShiftDetails.setText("Tap Add Shift after your next shift!");
        } else {
            Shift last = all.get(0);
            String job = (last.job == null || last.job.isEmpty()) ? "" : " · " + last.job;
            tvLastShift.setText(Utils.money(last.getTotalEarnings()));
            tvLastShiftDetails.setText(Utils.displayDate(last.date) + " · " + last.shiftType + job
                    + "\n" + Utils.money(last.getNetTips()) + " in tips"
                    + (last.hasSales() ? " · " + Utils.percent(last.getTipPercent()) : ""));
        }
    }

    private void showGoalDialog() {
        double current = Utils.getWeeklyGoal(this);

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("e.g. 800");
        if (current > 0) {
            input.setText(String.valueOf((long) current));
        }
        FrameLayout container = new FrameLayout(this);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setTitle("Weekly goal")
                .setMessage("How much do you want to make this week?")
                .setView(container)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        double goal = Double.parseDouble(input.getText().toString().trim());
                        Utils.setWeeklyGoal(this, Math.max(0, goal));
                    } catch (NumberFormatException ignored) {
                        // leave the goal as it was
                    }
                    refresh();
                })
                .setNegativeButton("Cancel", null);
        if (current > 0) {
            builder.setNeutralButton("Remove", (d, w) -> {
                Utils.setWeeklyGoal(this, 0);
                refresh();
            });
        }
        builder.show();
    }
}