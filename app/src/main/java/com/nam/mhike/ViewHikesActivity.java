package com.nam.mhike;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

public class ViewHikesActivity extends AppCompatActivity {

    private ListView lvHikes;
    private DatabaseHelper dbHelper;
    private List<Hike> hikeList;
    private ArrayAdapter<Hike> adapter;
    private boolean isSelectObservationMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_hikes);


        String mode = getIntent().getStringExtra("mode");
        if (mode != null && mode.equals("selectObservation")) {
            isSelectObservationMode = true;
        }

        // ------------------- TOOLBAR -------------------
        Toolbar toolbar = findViewById(R.id.toolbarViewHikes);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // ------------------- GRADIENT TOOLBAR -------------------
        int startColor = 0xFF0080FF; // xanh dương
        int endColor   = 0xFF008000; // xanh lá

        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{ startColor, endColor }
        );
        gradient.setCornerRadius(0f);

        toolbar.setBackground(gradient);

        // -----------------------------------------------------

        lvHikes = findViewById(R.id.lvHikes);
        dbHelper = new DatabaseHelper(this);

        setupListViewListener();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeData(null);
    }

    private void loadHikeData(String query) {
        if (query == null || query.isEmpty()) {
            hikeList = dbHelper.getAllHikes();
        } else {
            hikeList = dbHelper.searchHikes(query);
        }

        if (hikeList.isEmpty() && (query == null || query.isEmpty())) {
            Toast.makeText(this, "No hike have been saved yet.", Toast.LENGTH_LONG).show();
            lvHikes.setAdapter(null);
        } else if (hikeList.isEmpty() && query != null) {
            Toast.makeText(this, "No results found for: " + query, Toast.LENGTH_LONG).show();
            lvHikes.setAdapter(null);
        } else {
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, hikeList);
            lvHikes.setAdapter(adapter);
        }
    }

    private void setupListViewListener() {
        lvHikes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Hike selectedHike = hikeList.get(position);
                Intent intent;
                if (isSelectObservationMode) {

                    intent = new Intent(ViewHikesActivity.this, ObservationActivity.class);
                    intent.putExtra("HIKE_ID", selectedHike.getId());
                } else {

                    intent = new Intent(ViewHikesActivity.this, DetailHikeActivity.class);
                    intent.putExtra("HIKE_ID", selectedHike.getId());
                }
                startActivity(intent);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_view_hikes, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Search by trip name...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadHikeData(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadHikeData(newText);
                return true;
            }
        });

        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) { return true; }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                loadHikeData(null);
                return true;
            }
        });

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_reset) {
            confirmResetDatabase();
            return true;
        }
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmResetDatabase() {
        new AlertDialog.Builder(this)
                .setTitle("Comfirm Reset")
                .setMessage("Are you sure you want to delete all trip data?")
                .setPositiveButton("RESET", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.resetDatabase();
                        loadHikeData(null);
                        Toast.makeText(ViewHikesActivity.this, "All trip database entries have been deleted.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}