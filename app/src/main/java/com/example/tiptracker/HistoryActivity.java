package com.example.tiptracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Shift History screen: a scrolling list of every saved shift.
 * Tap a shift to edit or delete it.
 */
public class HistoryActivity extends AppCompatActivity {

    private ShiftDbHelper db;
    private ShiftAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_history);
        Utils.applySystemBarPadding(findViewById(R.id.main));

        db = new ShiftDbHelper(this);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerShifts);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ShiftAdapter(shift -> {
            Intent i = new Intent(this, AddShiftActivity.class);
            i.putExtra(AddShiftActivity.EXTRA_SHIFT_ID, shift.id);
            startActivity(i);
        });
        recycler.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Shift> shifts = db.getAllShifts();
        adapter.setShifts(shifts);
        tvEmpty.setVisibility(shifts.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
