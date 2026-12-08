package com.example.tiptracker;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shift History screen: a searchable list of every saved shift.
 * Tap a shift to edit or delete it. The download button exports to CSV.
 */
public class HistoryActivity extends AppCompatActivity {

    private ShiftDbHelper db;
    private ShiftAdapter adapter;
    private TextView tvEmpty, tvResultCount;
    private EditText etSearch;

    private List<Shift> allShifts = new ArrayList<>();
    private List<Shift> shownShifts = new ArrayList<>();

    /** Opens the "Save as" screen so the user picks where the CSV goes. */
    private final ActivityResultLauncher<String> exportLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/csv"), uri -> {
                if (uri != null) {
                    exportTo(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_history);
        Utils.applySystemBarPadding(findViewById(R.id.main));

        db = new ShiftDbHelper(this);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvResultCount = findViewById(R.id.tvResultCount);
        etSearch = findViewById(R.id.etSearch);

        RecyclerView recycler = findViewById(R.id.recyclerShifts);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ShiftAdapter(shift -> {
            Intent i = new Intent(this, AddShiftActivity.class);
            i.putExtra(AddShiftActivity.EXTRA_SHIFT_ID, shift.id);
            startActivity(i);
        });
        recycler.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { applySearch(); }
        });

        findViewById(R.id.btnExport).setOnClickListener(v -> {
            if (shownShifts.isEmpty()) {
                Toast.makeText(this, "No shifts to export", Toast.LENGTH_SHORT).show();
            } else {
                exportLauncher.launch("TipTracker_" + Utils.today() + ".csv");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        allShifts = db.getAllShifts();
        applySearch();
    }

    /** Filters the list by the search box. Every word typed must match. */
    private void applySearch() {
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.US);
        if (query.isEmpty()) {
            shownShifts = allShifts;
        } else {
            String[] words = query.split("\\s+");
            List<Shift> result = new ArrayList<>();
            for (Shift s : allShifts) {
                String text = Utils.searchableText(s);
                boolean matchesAll = true;
                for (String word : words) {
                    if (!text.contains(word)) {
                        matchesAll = false;
                        break;
                    }
                }
                if (matchesAll) {
                    result.add(s);
                }
            }
            shownShifts = result;
        }

        adapter.setShifts(shownShifts);
        ShiftSummary sum = ShiftSummary.from(shownShifts);
        tvResultCount.setText(sum.shiftCount + (sum.shiftCount == 1 ? " shift" : " shifts")
                + " · " + Utils.money(sum.totalEarnings));

        if (shownShifts.isEmpty()) {
            tvEmpty.setText(allShifts.isEmpty() ? "No shifts logged yet." : "No shifts match your search.");
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    /** Exports the shifts currently shown (all of them, or the search results). */
    private void exportTo(Uri uri) {
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) {
                throw new IOException("Could not open file");
            }
            CsvExporter.write(out, shownShifts);
            Toast.makeText(this, "Exported " + shownShifts.size() + " shifts", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}