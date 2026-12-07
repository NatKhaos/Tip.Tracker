package com.example.tiptracker;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.List;

/**
 * Summary screen: totals and averages for this week, this month, or all time.
 */
public class SummaryActivity extends AppCompatActivity {

    private ShiftDbHelper db;
    private TextView tvRange, tvTotal, tvShifts, tvHours, tvTips,
            tvAvgShift, tvAvgHour, tvBestDay;
    private MaterialButtonToggleGroup toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_summary);
        Utils.applySystemBarPadding(findViewById(R.id.main));

        db = new ShiftDbHelper(this);

        tvRange = findViewById(R.id.tvRange);
        tvTotal = findViewById(R.id.tvTotal);
        tvShifts = findViewById(R.id.tvShifts);
        tvHours = findViewById(R.id.tvHours);
        tvTips = findViewById(R.id.tvTips);
        tvAvgShift = findViewById(R.id.tvAvgShift);
        tvAvgHour = findViewById(R.id.tvAvgHour);
        tvBestDay = findViewById(R.id.tvBestDay);
        toggle = findViewById(R.id.toggleRange);

        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                showSummary();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        showSummary();
    }

    private void showSummary() {
        int checked = toggle.getCheckedButtonId();
        List<Shift> shifts;

        if (checked == R.id.btnMonth) {
            String[] month = Utils.thisMonth();
            shifts = db.getShiftsBetween(month[0], month[1]);
            tvRange.setText("This month: " + Utils.displayDate(month[0])
                    + " – " + Utils.displayDate(month[1]));
        } else if (checked == R.id.btnAll) {
            shifts = db.getAllShifts();
            tvRange.setText("All shifts");
        } else {
            String[] week = Utils.thisWeek();
            shifts = db.getShiftsBetween(week[0], week[1]);
            tvRange.setText("This week: " + Utils.displayDate(week[0])
                    + " – " + Utils.displayDate(week[1]));
        }

        ShiftSummary sum = ShiftSummary.from(shifts);
        tvTotal.setText(Utils.money(sum.totalEarnings));
        tvShifts.setText(String.valueOf(sum.shiftCount));
        tvHours.setText(Utils.hours(sum.totalHours));
        tvTips.setText(Utils.money(sum.totalNetTips));
        tvAvgShift.setText(Utils.money(sum.avgPerShift()));
        tvAvgHour.setText(Utils.money(sum.avgPerHour()));
        tvBestDay.setText(sum.bestDay);
    }
}
