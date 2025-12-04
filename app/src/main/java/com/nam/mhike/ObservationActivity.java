package com.nam.mhike;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ObservationActivity extends AppCompatActivity {

    private static final int REQUEST_DETAIL_OBSERVATION = 1001;
    private static final int REQUEST_LOCATION_PERMISSION = 1;

    private long hikeId;
    private DatabaseHelper dbHelper;
    private TextView tvHikeName;
    private EditText etObservation, etTime, etComment;
    private Button btnAddObservation, btnAddLocation;
    private ListView lvObservations;
    private SimpleCursorAdapter cursorAdapter;
    private Hike currentHike;

    private LocationManager locationManager;
    private LocationListener locationListener;
    private String currentLocationData = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation);

        dbHelper = new DatabaseHelper(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        hikeId = getIntent().getLongExtra("HIKE_ID", -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Error: No Hike Found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        currentHike = dbHelper.getHikeById(hikeId);

        mapViews();
        setupToolbar();
        setupTimePicker();
        loadObservations();
        setupListViewListener();

        btnAddObservation.setOnClickListener(v -> addObservation());
        btnAddLocation.setOnClickListener(v -> checkLocationPermission());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupToolbar() {
        // ------------------- TOOLBAR -------------------
        Toolbar toolbar = findViewById(R.id.toolbarObservation);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("View Observations");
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
    }

    private void mapViews() {
        tvHikeName = findViewById(R.id.tvHikeName);
        etObservation = findViewById(R.id.etObservation);
        etTime = findViewById(R.id.etTime);
        etComment = findViewById(R.id.etComment);
        btnAddObservation = findViewById(R.id.btnAddObservation);
        btnAddLocation = findViewById(R.id.btnAddLocation);
        lvObservations = findViewById(R.id.lvObservations);

        if (currentHike != null) {
            tvHikeName.setText("Name Of Hike Trip: " + currentHike.getName());
        }
    }

    private void setupTimePicker() {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        etTime.setText(String.format("%02d:%02d", hour, minute));

        etTime.setOnClickListener(v -> {
            TimePickerDialog dialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute1) ->
                            etTime.setText(String.format("%02d:%02d", hourOfDay, minute1)),
                    hour, minute, DateFormat.is24HourFormat(this));
            dialog.show();
        });
    }

    private void loadObservations() {
        Cursor cursor = dbHelper.getObservationsByHike(hikeId);

        cursorAdapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                cursor,
                new String[]{
                        DatabaseHelper.OBS_COLUMN_OBSERVATION,
                        DatabaseHelper.OBS_COLUMN_TIME
                },
                new int[]{
                        android.R.id.text1,
                        android.R.id.text2
                },
                0
        );

        lvObservations.setAdapter(cursorAdapter);

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No observations have been recorded yet.", Toast.LENGTH_SHORT).show();
        }
    }

    private void addObservation() {
        String obs = etObservation.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String comment = etComment.getText().toString().trim();
        String location = currentLocationData;

        if (obs.isEmpty()) {
            etObservation.setError("Mandatory!");
            return;
        }
        if (time.isEmpty()) {
            etTime.setError("Mandatory!");
            return;
        }

        dbHelper.insertObservation(hikeId, obs, time, comment, location, "");

        Toast.makeText(this, "ADDED!", Toast.LENGTH_SHORT).show();

        etObservation.setText("");
        etComment.setText("");
        currentLocationData = "";
        btnAddLocation.setText("ADD CURRENT LOCATION");

        loadObservations();
    }

    private void setupListViewListener() {
        lvObservations.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailObservationActivity.class);
            intent.putExtra("OBS_ID", id);
            intent.putExtra("HIKE_ID", hikeId);
            startActivityForResult(intent, REQUEST_DETAIL_OBSERVATION);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_DETAIL_OBSERVATION && resultCode == RESULT_OK) {
            loadObservations();
        }
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);

        } else getCurrentLocation();
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) &&
                !locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            Toast.makeText(this, "Bật GPS đi bro!", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Determining your current location......", Toast.LENGTH_SHORT).show();

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {

                String locationText;

                Geocoder geocoder = new Geocoder(ObservationActivity.this, Locale.getDefault());
                try {
                    List<Address> addresses =
                            geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);

                    if (addresses != null && !addresses.isEmpty()) {
                        Address a = addresses.get(0);
                        StringBuilder s = new StringBuilder();
                        for (int i = 0; i <= a.getMaxAddressLineIndex(); i++) {
                            s.append(a.getAddressLine(i)).append(", ");
                        }
                        locationText = s.toString().trim();
                        if (locationText.endsWith(",")) {
                            locationText = locationText.substring(0, locationText.length() - 1);
                        }
                    } else {
                        locationText = location.getLatitude() + "," + location.getLongitude();
                    }

                } catch (Exception e) {
                    locationText = location.getLatitude() + "," + location.getLongitude();
                }

                currentLocationData = locationText;
                btnAddLocation.setText(locationText);

                locationManager.removeUpdates(this);
                Toast.makeText(ObservationActivity.this, "Location saved.", Toast.LENGTH_SHORT).show();
            }
        };

        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
        locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locationListener);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}
