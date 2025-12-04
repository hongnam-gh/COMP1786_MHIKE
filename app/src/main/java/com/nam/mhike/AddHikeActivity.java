package com.nam.mhike;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Calendar;

public class AddHikeActivity extends AppCompatActivity {

    private EditText etName, etLocation, etDate, etLength, etDescription, etCost, etOrganizer;
    private RadioGroup rgParking;
    private Spinner spDifficulty;
    private Button btnSaveHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Animate toolbar gradient
        animateToolbarGradient(toolbar);

        // Map UI components
        mapViews();

        // Setup date picker
        setupDatePicker();

        // Save button click
        btnSaveHike.setOnClickListener(v -> saveHikeDetails());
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
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        etDescription = findViewById(R.id.etDescription);
        rgParking = findViewById(R.id.rgParking);
        spDifficulty = findViewById(R.id.spDifficulty);
        btnSaveHike = findViewById(R.id.btnSaveHike);
        etCost = findViewById(R.id.etCost);
        etOrganizer = findViewById(R.id.etOrganizer);
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(AddHikeActivity.this,
                    (view, year1, monthOfYear, dayOfMonth) ->
                            etDate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1),
                    year, month, day).show();
        });
    }

    private void saveHikeDetails() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String lengthStr = etLength.getText().toString().trim();
        String costStr = etCost.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String organizer = etOrganizer.getText().toString().trim();
        String parking = (rgParking.getCheckedRadioButtonId() == R.id.rbParkingYes) ? "Yes" : "No";
        String difficulty = spDifficulty.getSelectedItem().toString();

        // Validate required fields
        if (name.isEmpty()) { etName.setError("Hike Name is required!"); return; }
        if (location.isEmpty()) { etLocation.setError("Location is required!"); return; }
        if (date.isEmpty()) { etDate.setError("Date is required!"); return; }
        if (lengthStr.isEmpty()) { etLength.setError("Length is required!"); return; }
        if (costStr.isEmpty()) { etCost.setError("Estimated Cost is required!"); return; }


        if (location.matches(".*\\d.*")) { etLocation.setError("Location cannot contain numbers!"); return; }
        if (!organizer.isEmpty() && organizer.matches(".*\\d.*")) { etOrganizer.setError("Organizer Name cannot contain numbers!"); return; }


        showConfirmationDialog(name, location, date, parking, lengthStr, difficulty, description, costStr, organizer);
    }

    private void showConfirmationDialog(String name, String location, String date, String parking,
                                        String length, String difficulty, String description,
                                        String cost, String organizer) {
        String message =
                "1. Name: " + name + "\n\n" +
                        "2. Location: " + location + "\n\n" +
                        "3. Date: " + date + "\n\n" +
                        "4. Parking: " + parking + "\n\n" +
                        "5. Length: " + length + "\n\n" +
                        "6. Difficulty: " + difficulty + "\n\n" +
                        "7. Cost: " + cost + "\n\n" +
                        "8. Organizer: " + (organizer.isEmpty() ? "N/A" : organizer) + "\n\n" +
                        "9. Description: " + (description.isEmpty() ? "None" : description);

        new AlertDialog.Builder(this)
                .setTitle("Confirm Details")
                .setMessage(message)
                .setPositiveButton("Confirm & Save", (dialog, which) -> {
                    try {
                        DatabaseHelper dbHelper = new DatabaseHelper(AddHikeActivity.this);
                        double hikeLength = Double.parseDouble(length);
                        double hikeCost = Double.parseDouble(cost);

                        long result = dbHelper.insertHike(
                                name, location, date, parking, hikeLength, difficulty, description, hikeCost, organizer
                        );

                        if (result != -1) {
                            Toast.makeText(AddHikeActivity.this, "Hike saved successfully! " + result, Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(AddHikeActivity.this, "Error saving hike!", Toast.LENGTH_LONG).show();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(AddHikeActivity.this, "Number format error (Length/Cost)!", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Go Back to Edit", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void animateToolbarGradient(Toolbar toolbar) {
        int colorBlue = 0xFF0080FF;
        int colorGreen = 0xFF008000;

        GradientDrawable gradientDrawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{colorBlue, colorGreen, colorBlue}
        );
        gradientDrawable.setCornerRadius(0f);
        toolbar.setBackground(gradientDrawable);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(4000);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.RESTART);
        animator.addUpdateListener(animation -> {
            float fraction = (float) animation.getAnimatedValue();
            int width = toolbar.getWidth();
            if (width > 0) {
                gradientDrawable.setGradientCenter(fraction, 0.5f);
            }
        });
        animator.start();
    }
}
