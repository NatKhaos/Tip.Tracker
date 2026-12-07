package com.example.tiptracker;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import java.util.Calendar;

/**
 * Add / Edit Shift screen.
 * If opened with a shift id, it edits that shift; otherwise it adds a new one.
 */
public class AddShiftActivity extends AppCompatActivity {

    public static final String EXTRA_SHIFT_ID = "shift_id";
    private static final String[] SHIFT_TYPES = {"Lunch", "Dinner", "Double", "Brunch", "Other"};
    private static final String PREFS = "tiptracker_prefs";
    private static final String PREF_LAST_WAGE = "last_wage";

    private ShiftDbHelper db;
    private Shift shift;              // the shift being added or edited
    private String selectedDate;      // yyyy-MM-dd

    private Button btnDate;
    private Spinner spinnerType;
    private EditText etHours, etWage, etCash, etCard, etTipOut, etNotes;
    private TextView tvPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_shift);
        Utils.applySystemBarPadding(findViewById(R.id.main));

        db = new ShiftDbHelper(this);

        TextView tvTitle = findViewById(R.id.tvTitle);
        btnDate = findViewById(R.id.btnDate);
        spinnerType = findViewById(R.id.spinnerType);
        etHours = findViewById(R.id.etHours);
        etWage = findViewById(R.id.etWage);
        etCash = findViewById(R.id.etCash);
        etCard = findViewById(R.id.etCard);
        etTipOut = findViewById(R.id.etTipOut);
        etNotes = findViewById(R.id.etNotes);
        tvPreview = findViewById(R.id.tvPreview);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, SHIFT_TYPES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        long shiftId = getIntent().getLongExtra(EXTRA_SHIFT_ID, -1);
        if (shiftId != -1) {
            shift = db.getShift(shiftId);
        }

        if (shift != null) {
            // EDIT mode: fill in the saved values
            tvTitle.setText("Edit Shift");
            btnDelete.setVisibility(View.VISIBLE);
            selectedDate = shift.date;
            spinnerType.setSelection(indexOfType(shift.shiftType));
            etHours.setText(Utils.hours(shift.hours));
            etWage.setText(plain(shift.wage));
            etCash.setText(plain(shift.cashTips));
            etCard.setText(plain(shift.cardTips));
            etTipOut.setText(plain(shift.tipOut));
            etNotes.setText(shift.notes);
        } else {
            // ADD mode: start with today's date and the last wage used
            shift = new Shift();
            tvTitle.setText("Add Shift");
            btnDelete.setVisibility(View.GONE);
            selectedDate = Utils.today();
            spinnerType.setSelection(1); // Dinner
            String lastWage = getSharedPreferences(PREFS, MODE_PRIVATE)
                    .getString(PREF_LAST_WAGE, "");
            etWage.setText(lastWage);
        }
        btnDate.setText(Utils.displayDate(selectedDate));

        btnDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveShift());
        btnDelete.setOnClickListener(v -> confirmDelete());

        // Update the live preview whenever a number changes
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { updatePreview(); }
        };
        etHours.addTextChangedListener(watcher);
        etWage.addTextChangedListener(watcher);
        etCash.addTextChangedListener(watcher);
        etCard.addTextChangedListener(watcher);
        etTipOut.addTextChangedListener(watcher);
        updatePreview();
    }

    private void showDatePicker() {
        Calendar c = Utils.parseDbDate(selectedDate);
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day);
            selectedDate = Utils.toDbDate(picked);
            btnDate.setText(Utils.displayDate(selectedDate));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    /** Copies what's on screen into a Shift object. */
    private void readForm(Shift s) {
        s.date = selectedDate;
        s.shiftType = spinnerType.getSelectedItem().toString();
        s.hours = number(etHours);
        s.wage = number(etWage);
        s.cashTips = number(etCash);
        s.cardTips = number(etCard);
        s.tipOut = number(etTipOut);
        s.notes = etNotes.getText().toString().trim();
    }

    private void updatePreview() {
        Shift temp = new Shift();
        readForm(temp);
        tvPreview.setText("Net tips: " + Utils.money(temp.getNetTips())
                + "\nTotal earned: " + Utils.money(temp.getTotalEarnings())
                + "\nPer hour: " + Utils.money(temp.getHourlyRate()));
    }

    private void saveShift() {
        if (number(etHours) <= 0) {
            etHours.setError("Enter the hours you worked");
            etHours.requestFocus();
            return;
        }

        readForm(shift);
        if (shift.id == -1) {
            db.insertShift(shift);
            Toast.makeText(this, "Shift saved", Toast.LENGTH_SHORT).show();
        } else {
            db.updateShift(shift);
            Toast.makeText(this, "Shift updated", Toast.LENGTH_SHORT).show();
        }

        // Remember the wage so the next shift is faster to enter
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(PREF_LAST_WAGE, etWage.getText().toString().trim())
                .apply();

        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete shift?")
                .setMessage("This can't be undone.")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteShift(shift.id);
                    Toast.makeText(this, "Shift deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Reads a number from a text box; empty or invalid = 0. */
    private double number(EditText et) {
        String text = et.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            return 0;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 85.0 -> "85", 85.5 -> "85.50" (for filling in the edit form) */
    private String plain(double value) {
        if (value == 0) {
            return "";
        }
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.format(java.util.Locale.US, "%.2f", value);
    }

    private int indexOfType(String type) {
        for (int i = 0; i < SHIFT_TYPES.length; i++) {
            if (SHIFT_TYPES[i].equals(type)) {
                return i;
            }
        }
        return 0;
    }
}
