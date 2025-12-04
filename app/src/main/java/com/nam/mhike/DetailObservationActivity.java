package com.nam.mhike;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.format.DateFormat;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Calendar;

public class DetailObservationActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1001;

    private EditText etObservation, etTime, etComment;
    private TextView tvLocationDetail;
    private Button btnUpdateObservation, btnDeleteObservation, btnSeeItOnMap, btnPickImage;
    private ImageView ivObservationImageDetail;
    private ImageButton btnRemoveImageDetail;

    private DatabaseHelper dbHelper;
    private long observationId = -1;
    private long hikeId = -1;
    private Observation currentObservation;

    private Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_observation);

        dbHelper = new DatabaseHelper(this);

        observationId = getIntent().getLongExtra("OBS_ID", -1);
        hikeId = getIntent().getLongExtra("HIKE_ID", -1);

        mapViews();
        setupToolbar();

        if (observationId != -1) {
            fetchObservationData(observationId);
        } else {
            Toast.makeText(this, "Error: No Found ID.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupTimePicker();
        setupListeners();
    }

    private void mapViews() {
        etObservation = findViewById(R.id.etObservationDetail);
        etTime = findViewById(R.id.etTimeDetail);
        tvLocationDetail = findViewById(R.id.tvLocationDetail);
        etComment = findViewById(R.id.etCommentDetail);
        btnUpdateObservation = findViewById(R.id.btnUpdateObservation);
        btnDeleteObservation = findViewById(R.id.btnDeleteObservation);
        btnSeeItOnMap = findViewById(R.id.btnSeeItOnMap);
        ivObservationImageDetail = findViewById(R.id.ivObservationImageDetail);
        btnPickImage = findViewById(R.id.btnPickImage);


        btnRemoveImageDetail = findViewById(R.id.btnRemoveImageDetail);
        btnRemoveImageDetail.setVisibility(View.GONE);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbarDetailObs);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        }

        // ------------------- GRADIENT CHO TOOLBAR -------------------
        int startColor = 0xFF0080FF;
        int endColor   = 0xFF008000;

        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{ startColor, endColor }
        );
        gradient.setCornerRadius(0f);
        toolbar.setBackground(gradient);
        toolbar.setTitleTextColor(0xFFFFFFFF);
    }

    private void setupListeners() {
        btnUpdateObservation.setOnClickListener(v -> attemptUpdateObservation());
        btnDeleteObservation.setOnClickListener(v -> confirmDeleteObservation());
        btnSeeItOnMap.setOnClickListener(v -> viewOnGoogleMaps());
        btnPickImage.setOnClickListener(v -> pickImage());
        btnRemoveImageDetail.setOnClickListener(v -> {
            selectedImageUri = null;
            ivObservationImageDetail.setImageBitmap(null);
            ivObservationImageDetail.setVisibility(View.GONE);
            btnRemoveImageDetail.setVisibility(View.GONE);
        });
    }

    private void setupTimePicker() {
        etTime.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            String currentTime = etTime.getText().toString();
            int hour = c.get(Calendar.HOUR_OF_DAY);
            int minute = c.get(Calendar.MINUTE);

            if (!currentTime.isEmpty() && currentTime.contains(":")) {
                try {
                    String[] parts = currentTime.split(":");
                    hour = Integer.parseInt(parts[0]);
                    minute = Integer.parseInt(parts[1]);
                } catch (NumberFormatException ignored) {}
            }

            TimePickerDialog timePickerDialog = new TimePickerDialog(DetailObservationActivity.this,
                    (view, hourOfDay, minute1) -> etTime.setText(String.format("%02d:%02d", hourOfDay, minute1)),
                    hour, minute, DateFormat.is24HourFormat(DetailObservationActivity.this));
            timePickerDialog.show();
        });
    }

    private void fetchObservationData(long id) {
        currentObservation = dbHelper.getObservationById(id);

        if (currentObservation != null) {
            etObservation.setText(currentObservation.getObservation());
            etTime.setText(currentObservation.getTime());
            tvLocationDetail.setText(currentObservation.getLocationData());
            etComment.setText(currentObservation.getComment());

            String imagePath = currentObservation.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                File imgFile = new File(imagePath);
                if (imgFile.exists()) {
                    ivObservationImageDetail.setVisibility(View.VISIBLE);
                    btnRemoveImageDetail.setVisibility(View.VISIBLE);
                    Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    ivObservationImageDetail.setImageBitmap(bitmap);
                } else {
                    ivObservationImageDetail.setVisibility(View.GONE);
                    btnRemoveImageDetail.setVisibility(View.GONE);
                }
            } else {
                ivObservationImageDetail.setVisibility(View.GONE);
                btnRemoveImageDetail.setVisibility(View.GONE);
            }

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Observation");
            }
        } else {
            Toast.makeText(this, "Error: Unable to load observation data.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void attemptUpdateObservation() {
        String observation = etObservation.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String location = currentObservation != null ? currentObservation.getLocationData() : "";
        String comment = etComment.getText().toString().trim();
        String imagePath = null;

        if (selectedImageUri != null) {
            imagePath = copyImageToInternal(selectedImageUri);
        } else if (currentObservation != null && ivObservationImageDetail.getVisibility() == View.VISIBLE) {
            imagePath = currentObservation.getImagePath();
        }

        if (observation.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Observation and Time are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        int rowsAffected = dbHelper.updateObservation(observationId, observation, time, comment, location, imagePath);
        if (rowsAffected > 0) {
            Toast.makeText(this, "Observation updated successfully!", Toast.LENGTH_LONG).show();
            Intent resultIntent = new Intent();
            resultIntent.putExtra("OBS_UPDATED", true);
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Unable to update observation.", Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDeleteObservation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Confirmation")
                .setMessage("Are you sure you want to delete this observation?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    int rowsDeleted = dbHelper.deleteObservation(observationId);
                    if (rowsDeleted > 0) {
                        Toast.makeText(DetailObservationActivity.this, "Observation deleted successfully.", Toast.LENGTH_LONG).show();
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("OBS_UPDATED", true);
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    } else {
                        Toast.makeText(DetailObservationActivity.this, "Error deleting observation.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void viewOnGoogleMaps() {
        if (currentObservation == null) return;

        String locationData = currentObservation.getLocationData();
        if (locationData == null || locationData.isEmpty() || locationData.contains("0,0")) {
            Toast.makeText(this, "No valid location data available to view.", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri gmmIntentUri = Uri.parse("geo:" + locationData + "?q=" + Uri.encode(locationData));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            String uri = "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(locationData);
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        }
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            if (data != null && data.getData() != null) {
                selectedImageUri = data.getData();
                ivObservationImageDetail.setVisibility(View.VISIBLE);
                btnRemoveImageDetail.setVisibility(View.VISIBLE);
                ivObservationImageDetail.setImageURI(selectedImageUri);

                try {
                    getContentResolver().takePersistableUriPermission(selectedImageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException ignored) {}
            }
        }
    }

    private String copyImageToInternal(Uri uri) {
        try {
            ContentResolver cr = getContentResolver();
            String fileName = getFileName(uri);
            File file = new File(getFilesDir(), fileName);

            try (InputStream in = cr.openInputStream(uri); FileOutputStream out = new FileOutputStream(file)) {
                byte[] buffer = new byte[1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }

            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getFileName(Uri uri) {
        String result = "image_" + System.currentTimeMillis() + ".jpg";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) result = cursor.getString(idx);
            }
        } catch (Exception ignored) {}
        return result;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
