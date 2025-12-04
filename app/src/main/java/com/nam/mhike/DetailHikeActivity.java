package com.nam.mhike;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Calendar;

public class DetailHikeActivity extends AppCompatActivity {

    private EditText etName, etLocation, etDate, etLength, etDescription, etCost, etOrganizer;
    private RadioGroup rgParking;
    private RadioButton rbParkingYes, rbParkingNo;
    private Spinner spDifficulty;
    private Button btnUpdateHike, btnDeleteHike;

    private DatabaseHelper dbHelper;
    private long hikeId = -1;
    private Hike currentHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_hike);

        dbHelper = new DatabaseHelper(this);

        // ------------------- TOOLBAR -------------------
        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // ------------------- GRADIENT CHO TOOLBAR -------------------
        int startColor = Color.parseColor("#0080FF");
        int endColor   = Color.parseColor("#008000");

        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{ startColor, endColor }
        );
        gradient.setCornerRadius(0f);

        toolbar.setBackground(gradient);
        toolbar.setTitleTextColor(Color.WHITE);

        // Map Views
        mapViews();

        // Get Hike ID
        hikeId = getIntent().getLongExtra("HIKE_ID", -1);

        if (hikeId != -1) {
            fetchHikeData(hikeId);
        } else {
            Toast.makeText(this, "Hike ID not found.", Toast.LENGTH_LONG).show();
            finish();
        }

        // Date picker
        setupDatePicker();

        btnUpdateHike.setOnClickListener(v -> attemptUpdateHike());
        btnDeleteHike.setOnClickListener(v -> confirmDeleteHike());
    }

    private void fetchHikeData(long id) {
        currentHike = dbHelper.getHikeById(id);

        if (currentHike != null) {
            etName.setText(currentHike.getName());
            etLocation.setText(currentHike.getLocation());
            etDate.setText(currentHike.getDate());
            etLength.setText(String.valueOf(currentHike.getLength()));
            etDescription.setText(currentHike.getDescription());
            etCost.setText(String.valueOf(currentHike.getCost()));
            etOrganizer.setText(currentHike.getOrganizer());

            if (currentHike.getParking().equals("Yes")) rbParkingYes.setChecked(true);
            else rbParkingNo.setChecked(true);

            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spDifficulty.getAdapter();
            if (adapter != null) {
                for (int i = 0; i < adapter.getCount(); i++) {
                    if (adapter.getItem(i).toString().equalsIgnoreCase(currentHike.getDifficulty())) {
                        spDifficulty.setSelection(i);
                        break;
                    }
                }
            }

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Hike: " + currentHike.getName());
            }

        } else {
            Toast.makeText(this, "Error loading data.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void mapViews() {
        etName = findViewById(R.id.etNameDetail);
        etLocation = findViewById(R.id.etLocationDetail);
        etDate = findViewById(R.id.etDateDetail);
        etLength = findViewById(R.id.etLengthDetail);
        etDescription = findViewById(R.id.etDescriptionDetail);
        etCost = findViewById(R.id.etCostDetail);
        etOrganizer = findViewById(R.id.etOrganizerDetail);
        rgParking = findViewById(R.id.rgParkingDetail);
        rbParkingYes = findViewById(R.id.rbParkingYesDetail);
        rbParkingNo = findViewById(R.id.rbParkingNoDetail);
        spDifficulty = findViewById(R.id.spDifficultyDetail);
        btnUpdateHike = findViewById(R.id.btnUpdateHike);
        btnDeleteHike = findViewById(R.id.btnDeleteHike);
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(
                    DetailHikeActivity.this,
                    (view, year1, monthOfYear, dayOfMonth) ->
                            etDate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1),
                    year, month, day
            ).show();
        });
    }

    private void attemptUpdateHike() {
        if (hikeId == -1) return;

        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String lengthStr = etLength.getText().toString().trim();
        String costStr = etCost.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String organizer = etOrganizer.getText().toString().trim();

        int selectedParkingId = rgParking.getCheckedRadioButtonId();
        String parking = (selectedParkingId == R.id.rbParkingYesDetail) ? "Yes" : "No";
        String difficulty = spDifficulty.getSelectedItem().toString();

        if (name.isEmpty() || location.isEmpty() || date.isEmpty() || lengthStr.isEmpty() || costStr.isEmpty()) {
            Toast.makeText(this, "Missing fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double hikeLength = Double.parseDouble(lengthStr);
            double hikeCost = Double.parseDouble(costStr);

            int rowsAffected = dbHelper.updateHike(
                    hikeId, name, location, date, parking, hikeLength, difficulty, description, hikeCost, organizer
            );

            if (rowsAffected > 0) {
                Toast.makeText(this, "Updated!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Update failed.", Toast.LENGTH_LONG).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number!", Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDeleteHike() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Hike")
                .setMessage("Are you sure?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    int rowsDeleted = dbHelper.deleteHike(hikeId);
                    if (rowsDeleted > 0) {
                        Toast.makeText(this, "Deleted.", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error deleting.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
