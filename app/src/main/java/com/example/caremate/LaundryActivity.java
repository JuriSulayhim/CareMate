package com.example.caremate;

import android.Manifest;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;

/** Screen 5 - Nearby Laundries (FR5 find, FR6 filter, FR8 map) */
public class LaundryActivity extends AppCompatActivity implements OnMapReadyCallback {

    public static final String EXTRA_SERVICE = "service";
    public static final String EXTRA_LAUNDRY_ID = "laundry_id";
    public static final String EXTRA_DISTANCE = "distance";

    private static final int LOCATION_REQUEST = 1;

    // IAU campus (Lecture 12-13). Used when the user's location is not known.
    private static final LatLng IAU = new LatLng(26.3564625, 50.1774613);

    // FR5: the user's current location (starts as IAU until the phone gives a location)
    private double userLat = IAU.latitude;
    private double userLng = IAU.longitude;

    private DatabaseHelper dbHelper;
    private GoogleMap mMap;
    private LinearLayout laundryList;
    private TextView txtStatus;
    private String selectedService;     // null = show all laundries
    private AirplaneModeReceiver airplaneReceiver;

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

        // FR5: read the user's location if the permission was already given
        readUserLocation();

        // Filter sent from Care Details (can be null)
        selectedService = getIntent().getStringExtra(EXTRA_SERVICE);

        // Lecture 12-13: get the map fragment and wait until the map is ready
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // FR6: filter buttons
        setFilterButton(R.id.btnAll, null);
        setFilterButton(R.id.btnHandWash, DatabaseHelper.COL_HAND_WASH);
        setFilterButton(R.id.btnDryClean, DatabaseHelper.COL_DRY_CLEAN);
        setFilterButton(R.id.btnDelicate, DatabaseHelper.COL_DELICATE);
        setFilterButton(R.id.btnEmbellishment, DatabaseHelper.COL_EMBELLISHMENT_CARE);
    }

    private void setFilterButton(int buttonId, final String service) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedService = service;
                new LoadLaundriesTask().execute(selectedService);
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.addMarker(new MarkerOptions().position(IAU).title("IAU Campus")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(userLat, userLng), 13));
        enableMyLocation();

        // Load the laundries from the database in the background (Lecture 14-15)
        new LoadLaundriesTask().execute(selectedService);
    }

    // ------------------------------------------------------------------ "Where am I?" (Lecture 12-13)

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            // Ask the user for the location permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_REQUEST);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED && mMap != null) {
            enableMyLocation();
            // Now we can use the real location: measure the distances again
            readUserLocation();
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(userLat, userLng), 13));
            new LoadLaundriesTask().execute(selectedService);
        }
    }

    /** FR5: gets the phone's last known location. If there is none, IAU is used. */
    private void readUserLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        Location best = null;
        try {
            for (String provider : locationManager.getProviders(true)) {
                Location location = locationManager.getLastKnownLocation(provider);
                if (location != null && (best == null || location.getAccuracy() < best.getAccuracy())) {
                    best = location;
                }
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
        if (best != null) {
            userLat = best.getLatitude();
            userLng = best.getLongitude();
        }
    }

    // ------------------------------------------------------------------ Broadcast receiver (Lecture 10-11)

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        registerReceiver(airplaneReceiver, filter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(airplaneReceiver);
    }

    // ------------------------------------------------------------------ AsyncTask (Lecture 14-15)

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
                Location.distanceBetween(userLat, userLng,
                        laundry.getLatitude(), laundry.getLongitude(), result);
                laundry.setDistanceKm(result[0] / 1000.0);
            }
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

        // Markers: clear the map, then add IAU and one marker per laundry
        if (mMap != null) {
            mMap.clear();
            mMap.addMarker(new MarkerOptions().position(IAU).title("IAU Campus")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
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
