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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.Calendar;
import java.util.Locale;

/**
 * Add / Edit Shift screen.
 * If opened with a shift id, it edits that shift; otherwise it adds a new one.
 */
public class AddShiftActivity extends AppCompatActivity {

    public static final String EXTRA_SHIFT_ID = "shift_id";
    private static final String PREF_LAST_WAGE = "last_wage";
    private static final String PREF_LAST_JOB = "last_job";

    private ShiftDbHelper db;
    private Shift shift;              // the shift being added or edited
    private String selectedDate;      // yyyy-MM-dd

    private Button btnDate;
    private ChipGroup chipGroupType;
    private MaterialAutoCompleteTextView etJob;
    private EditText etHours, etWage, etGross, etNet, etCash, etCard, etTipOut, etNotes;
    private TextView tvPreviewTotal, tvPreviewDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_shift);
        Utils.applySystemBarPadding(findViewById(R.id.main));

        db = new ShiftDbHelper(this);
        SharedPreferences prefs = getSharedPreferences(Utils.PREFS, MODE_PRIVATE);

        TextView tvTitle = findViewById(R.id.tvTitle);
        btnDate = findViewById(R.id.btnDate);
        chipGroupType = findViewById(R.id.chipGroupType);
        etJob = findViewById(R.id.etJob);
        etHours = findViewById(R.id.etHours);
        etWage = findViewById(R.id.etWage);
        etGross = findViewById(R.id.etGross);
        etNet = findViewById(R.id.etNet);
        etCash = findViewById(R.id.etCash);
        etCard = findViewById(R.id.etCard);
        etTipOut = findViewById(R.id.etTipOut);
        etNotes = findViewById(R.id.etNotes);
        tvPreviewTotal = findViewById(R.id.tvPreviewTotal);
        tvPreviewDetails = findViewById(R.id.tvPreviewDetails);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);

        // Job suggestions from jobs used before
        ArrayAdapter<String> jobAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, db.getJobs());
        etJob.setAdapter(jobAdapter);

        long shiftId = getIntent().getLongExtra(EXTRA_SHIFT_ID, -1);
        if (shiftId != -1) {
            shift = db.getShift(shiftId);
        }

        if (shift != null) {
            // EDIT mode: fill in the saved values
            tvTitle.setText("Edit Shift");
            btnDelete.setVisibility(View.VISIBLE);
            selectedDate = shift.date;
            selectShiftType(shift.shiftType);
            etJob.setText(shift.job, false);
            etHours.setText(Utils.hours(shift.hours));
            etWage.setText(plain(shift.wage));
            etGross.setText(plain(shift.grossSales));
            etNet.setText(plain(shift.netSales));
            etCash.setText(plain(shift.cashTips));
            etCard.setText(plain(shift.cardTips));
            etTipOut.setText(plain(shift.tipOut));
            etNotes.setText(shift.notes);
        } else {
            // ADD mode: today's date, last job and last wage used
            shift = new Shift();
            tvTitle.setText("Add Shift");
            btnDelete.setVisibility(View.GONE);
            selectedDate = Utils.today();
            selectShiftType("Dinner");
            etJob.setText(prefs.getString(PREF_LAST_JOB, ""), false);
            etWage.setText(prefs.getString(PREF_LAST_WAGE, ""));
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
        for (EditText et : new EditText[]{etHours, etWage, etGross, etNet, etCash, etCard, etTipOut}) {
            et.addTextChangedListener(watcher);
        }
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

    private void selectShiftType(String type) {
        for (int i = 0; i < chipGroupType.getChildCount(); i++) {
            View child = chipGroupType.getChildAt(i);
            if (child instanceof Chip && ((Chip) child).getText().toString().equals(type)) {
                chipGroupType.check(child.getId());
                return;
            }
        }
        chipGroupType.check(R.id.chipDinner);
    }

    private String selectedShiftType() {
        Chip chip = findViewById(chipGroupType.getCheckedChipId());
        return chip != null ? chip.getText().toString() : "Other";
    }

    /** Copies what's on screen into a Shift object. */
    private void readForm(Shift s) {
        s.date = selectedDate;
        s.job = etJob.getText().toString().trim();
        s.shiftType = selectedShiftType();
        s.hours = number(etHours);
        s.wage = number(etWage);
        s.grossSales = number(etGross);
        s.netSales = number(etNet);
        s.cashTips = number(etCash);
        s.cardTips = number(etCard);
        s.tipOut = number(etTipOut);
        s.notes = etNotes.getText().toString().trim();
    }

    private void updatePreview() {
        Shift temp = new Shift();
        readForm(temp);
        tvPreviewTotal.setText(Utils.money(temp.getTotalEarnings()));
        tvPreviewDetails.setText("Net tips " + Utils.money(temp.getNetTips())
                + "  ·  " + Utils.money(temp.getHourlyRate()) + "/hr"
                + "  ·  Tip % " + (temp.hasSales() ? Utils.percent(temp.getTipPercent()) : "—"));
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

        // Remember wage and job so the next shift is faster to enter
        getSharedPreferences(Utils.PREFS, MODE_PRIVATE).edit()
                .putString(PREF_LAST_WAGE, etWage.getText().toString().trim())
                .putString(PREF_LAST_JOB, shift.job)
                .apply();

        finish();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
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
        return String.format(Locale.US, "%.2f", value);
    }
}