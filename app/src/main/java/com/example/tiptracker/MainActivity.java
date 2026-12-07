package com.example.tiptracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import java.util.List;

/**
 * Home / Dashboard screen.
 * Shows this week's earnings, average per hour, the last shift,
 * and buttons to the other screens.
 */
public class MainActivity extends AppCompatActivity {

    private ShiftDbHelper db;
    private TextView tvWeekTotal, tvWeekHourly, tvWeekShifts, tvLastShift;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        Utils.applySystemBarPadding(findViewById(R.id.main));

        db = new ShiftDbHelper(this);

        tvWeekTotal = findViewById(R.id.tvWeekTotal);
        tvWeekHourly = findViewById(R.id.tvWeekHourly);
        tvWeekShifts = findViewById(R.id.tvWeekShifts);
        tvLastShift = findViewById(R.id.tvLastShift);

        Button btnAdd = findViewById(R.id.btnAddShift);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnSummary = findViewById(R.id.btnSummary);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddShiftActivity.class)));
        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        btnSummary.setOnClickListener(v ->
                startActivity(new Intent(this, SummaryActivity.class)));
    }

    /** Runs every time the screen comes back, so numbers stay up to date. */
    @Override
    protected void onResume() {
        super.onResume();

        String[] week = Utils.thisWeek();
        ShiftSummary sum = ShiftSummary.from(db.getShiftsBetween(week[0], week[1]));
        tvWeekTotal.setText(Utils.money(sum.totalEarnings));
        tvWeekHourly.setText("Avg " + Utils.money(sum.avgPerHour()) + " / hr");
        tvWeekShifts.setText(sum.shiftCount + (sum.shiftCount == 1 ? " shift" : " shifts")
                + " · " + Utils.hours(sum.totalHours) + " hrs");

        List<Shift> all = db.getAllShifts();
        if (all.isEmpty()) {
            tvLastShift.setText("No shifts yet. Tap Add Shift after your next shift!");
        } else {
            Shift last = all.get(0);
            tvLastShift.setText(Utils.displayDate(last.date) + " · " + last.shiftType
                    + "\n" + Utils.money(last.getTotalEarnings())
                    + " (" + Utils.money(last.getNetTips()) + " in tips)");
        }
    }
}
