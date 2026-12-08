package com.example.tiptracker;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Summary screen: totals and averages for this week, this month, or all time,
 * for all jobs or one job.
 */
public class SummaryActivity extends AppCompatActivity {

    private static final String ALL_JOBS = "All jobs";

    private ShiftDbHelper db;
    private TextView tvRange, tvTotal, tvShifts, tvHours, tvGross, tvNet, tvTipPct,
            tvTips, tvAvgShift, tvAvgHour, tvBestDay;
    private MaterialButtonToggleGroup toggle;
    private MaterialAutoCompleteTextView dropJob;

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
        tvGross = findViewById(R.id.tvGross);
        tvNet = findViewById(R.id.tvNet);
        tvTipPct = findViewById(R.id.tvTipPct);
        tvTips = findViewById(R.id.tvTips);
        tvAvgShift = findViewById(R.id.tvAvgShift);
        tvAvgHour = findViewById(R.id.tvAvgHour);
        tvBestDay = findViewById(R.id.tvBestDay);
        toggle = findViewById(R.id.toggleRange);
        dropJob = findViewById(R.id.dropJob);

        dropJob.setText(ALL_JOBS, false);
        dropJob.setOnItemClickListener((parent, view, position, id) -> showSummary());

        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                showSummary();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadJobs();
        showSummary();
    }

    /** Fills the job dropdown with "All jobs" + every job used. */
    private void loadJobs() {
        List<String> jobs = db.getJobs();
        List<String> items = new ArrayList<>();
        items.add(ALL_JOBS);
        items.addAll(jobs);
        dropJob.setSimpleItems(items.toArray(new String[0]));

        String current = dropJob.getText().toString();
        if (!items.contains(current)) {
            dropJob.setText(ALL_JOBS, false);
        }
    }

    private void showSummary() {
        int checked = toggle.getCheckedButtonId();
        List<Shift> shifts;
        String rangeText;

        if (checked == R.id.btnMonth) {
            String[] month = Utils.thisMonth();
            shifts = db.getShiftsBetween(month[0], month[1]);
            rangeText = Utils.monthName(month[0]);
        } else if (checked == R.id.btnAll) {
            shifts = db.getAllShifts();
            rangeText = "All shifts";
        } else {
            String[] week = Utils.thisWeek();
            shifts = db.getShiftsBetween(week[0], week[1]);
            rangeText = Utils.displayDate(week[0]) + " – " + Utils.displayDate(week[1]);
        }

        String job = dropJob.getText().toString();
        if (!ALL_JOBS.equals(job)) {
            shifts = ShiftSummary.filterByJob(shifts, job);
            rangeText += " · " + job;
        }
        tvRange.setText(rangeText);

        ShiftSummary sum = ShiftSummary.from(shifts);
        tvTotal.setText(Utils.money(sum.totalEarnings));
        tvShifts.setText(String.valueOf(sum.shiftCount));
        tvHours.setText(Utils.hours(sum.totalHours));
        tvGross.setText(Utils.money(sum.totalGrossSales));
        tvNet.setText(Utils.money(sum.totalNetSales));
        tvTipPct.setText(sum.hasTipPercent() ? Utils.percent(sum.avgTipPercent()) : "—");
        tvTips.setText(Utils.money(sum.totalNetTips));
        tvAvgShift.setText(Utils.money(sum.avgPerShift()));
        tvAvgHour.setText(Utils.money(sum.avgPerHour()));
        tvBestDay.setText(sum.bestDay);
    }
}