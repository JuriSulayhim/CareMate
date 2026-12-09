package com.example.caremate;

import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import android.content.SharedPreferences;
import android.util.Log;

/** Screen 5 - Nearby Laundries (FR5 find, FR6 filter, FR8 map) */
public class LaundryActivity extends AppCompatActivity implements OnMapReadyCallback {

    public static final String EXTRA_SERVICE = "service";
    public static final String EXTRA_LAUNDRY_ID = "laundry_id";
    public static final String EXTRA_DISTANCE = "distance";

    // FR5: the user's current location. It is shown as a pin on the map,
    // and the distance to every laundry is measured from here.
    private static final LatLng CURRENT_LOCATION = new LatLng(26.3564625, 50.1774613);

    // tag for the lifecycle messages in Logcat
    private static final String TAG = "LaundryActivity";

    // SharedPreferences file and key for the last filter the user chose
    private static final String PREFS_NAME = "AbayaCarePrefs";
    private static final String KEY_LAST_FILTER = "last_filter";
    private SharedPreferences sharedPreferences;

    private DatabaseHelper dbHelper;
    private GoogleMap mMap;
    private LinearLayout laundryList;
    private TextView txtStatus;
    private String selectedService;     // null = show all laundries
    private AirplaneModeReceiver airplaneReceiver;

    // The 5 filter buttons, used to show which one is selected
    private int[] filterIds = {R.id.btnAll, R.id.btnHandWash, R.id.btnDryClean,
            R.id.btnDelicate, R.id.btnEmbellishment};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearby);

        // Show the back arrow (←) in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        laundryList = findViewById(R.id.laundryList);
        txtStatus = findViewById(R.id.txtStatus);
        airplaneReceiver = new AirplaneModeReceiver();

        Log.d(TAG, "onCreate");

        // if Care Details did not send a filter, use the last one the user chose
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (selectedService == null) {
            String lastFilter = sharedPreferences.getString(KEY_LAST_FILTER, "");
            if (!lastFilter.isEmpty()) {
                selectedService = lastFilter;
            }
        }

        // Get the map fragment and wait until the map is ready
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // FR6: filter buttons
        setFilterButton(R.id.btnAll, null);
        setFilterButton(R.id.btnHandWash, DatabaseHelper.COL_HAND_WASH);
        setFilterButton(R.id.btnDryClean, DatabaseHelper.COL_DRY_CLEAN);
        setFilterButton(R.id.btnDelicate, DatabaseHelper.COL_DELICATE);
        setFilterButton(R.id.btnEmbellishment, DatabaseHelper.COL_EMBELLISHMENT_CARE);

        // Colour the filter that was sent from Care Details (or "All")
        highlightFilter(buttonForService(selectedService));
    }

    private void setFilterButton(int buttonId, final String service) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedService = service;
                highlightFilter(v.getId());
                // save the chosen filter ("" means All)
                SharedPreferences.Editor editor = sharedPreferences.edit();
                if (service == null) {
                    editor.putString(KEY_LAST_FILTER, "");
                } else {
                    editor.putString(KEY_LAST_FILTER, service);
                }
                editor.apply();
                new LoadLaundriesTask().execute(selectedService);
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(CURRENT_LOCATION, 13));

        // Load the laundries from the database in the background
        new LoadLaundriesTask().execute(selectedService);
    }

    /** Pin for the user's current location (blue, so it looks different from the laundries) */
    private void addCurrentLocationPin() {
        mMap.addMarker(new MarkerOptions().position(CURRENT_LOCATION).title("Current location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
    }

    /** Shows the selected filter button in plum, the others in white */
    private void highlightFilter(int selectedId) {
        for (int i = 0; i < filterIds.length; i++) {
            Button button = findViewById(filterIds[i]);
            if (filterIds[i] == selectedId) {
                button.setBackgroundResource(R.drawable.bg_chip_selected);
                button.setTextColor(getResources().getColor(R.color.white));
            } else {
                button.setBackgroundResource(R.drawable.bg_chip);
                button.setTextColor(getResources().getColor(R.color.text_dark));
            }
        }
    }

    /** Which filter button belongs to a service column */
    private int buttonForService(String service) {
        if (DatabaseHelper.COL_HAND_WASH.equals(service)) {
            return R.id.btnHandWash;
        } else if (DatabaseHelper.COL_DRY_CLEAN.equals(service)) {
            return R.id.btnDryClean;
        } else if (DatabaseHelper.COL_DELICATE.equals(service)) {
            return R.id.btnDelicate;
        } else if (DatabaseHelper.COL_EMBELLISHMENT_CARE.equals(service)) {
            return R.id.btnEmbellishment;
        }
        return R.id.btnAll;
    }

    // ------------------------------------------------------------------ Broadcast receiver

    // lifecycle methods with Log.d (see the messages in Logcat, filter: LaundryActivity)
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        IntentFilter filter = new IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        registerReceiver(airplaneReceiver, filter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
        unregisterReceiver(airplaneReceiver);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    // ------------------------------------------------------------------ AsyncTask

    /** Reads the laundries from SQLite on a background thread, then shows them on the UI thread. */
    private class LoadLaundriesTask extends AsyncTask<String, Void, ArrayList<Laundry>> {

        @Override
        protected void onPreExecute() {
            txtStatus.setText(R.string.loading);
        }

        @Override
        protected ArrayList<Laundry> doInBackground(String... params) {
            // Database work happens here, not on the main thread
            ArrayList<Laundry> laundries = dbHelper.getLaundries(params[0]);
            float[] result = new float[1];
            for (int i = 0; i < laundries.size(); i++) {
                Laundry laundry = laundries.get(i);
                Location.distanceBetween(CURRENT_LOCATION.latitude, CURRENT_LOCATION.longitude,
                        laundry.getLatitude(), laundry.getLongitude(), result);
                laundry.setDistanceKm(result[0] / 1000.0);
            }

            // FR5: nearest laundry first
            Collections.sort(laundries, new Comparator<Laundry>() {
                @Override
                public int compare(Laundry a, Laundry b) {
                    return Double.compare(a.getDistanceKm(), b.getDistanceKm());
                }
            });
            return laundries;
        }

        @Override
        protected void onPostExecute(ArrayList<Laundry> laundries) {
            showLaundries(laundries);
        }
    }

    private void showLaundries(ArrayList<Laundry> laundries) {
        laundryList.removeAllViews();
        if (laundries.isEmpty()) {
            txtStatus.setText(R.string.no_laundries);
        } else {
            txtStatus.setText(laundries.size() + " laundries found");
        }

        // Markers: clear the map, then add the current location and one marker per laundry
        if (mMap != null) {
            mMap.clear();
            addCurrentLocationPin();
        }

        for (int i = 0; i < laundries.size(); i++) {
            final Laundry laundry = laundries.get(i);
            final String distance = String.format("%.1f km", laundry.getDistanceKm());

            if (mMap != null) {
                LatLng position = new LatLng(laundry.getLatitude(), laundry.getLongitude());
                mMap.addMarker(new MarkerOptions().position(position)
                        .title(laundry.getName())
                        .snippet(laundry.getServicesText()));
            }

            // Create one row from item_laundry.xml
            View row = getLayoutInflater().inflate(R.layout.item_laundry, laundryList, false);
            TextView txtName = row.findViewById(R.id.txtName);
            TextView txtDistance = row.findViewById(R.id.txtDistance);
            TextView txtRating = row.findViewById(R.id.txtRating);
            TextView txtServices = row.findViewById(R.id.txtServices);
            txtName.setText(laundry.getName());
            txtDistance.setText(distance);
            txtRating.setText("★ " + laundry.getRating());
            txtServices.setText(laundry.getServicesText());

            // Tap a row to open Laundry Details
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(LaundryActivity.this, LaundryDetailsActivity.class);
                    intent.putExtra(EXTRA_LAUNDRY_ID, laundry.getId());
                    intent.putExtra(EXTRA_DISTANCE, distance);
                    startActivity(intent);
                }
            });
            laundryList.addView(row);
        }
    }

    /** Back arrow in the app bar: close this screen and return to the previous one */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
