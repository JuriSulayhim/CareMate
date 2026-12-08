package com.example.caremate;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;

/** Laundry Map (FR8): displays all laundry locations on a Google Map (Lecture 12-13) */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    // The user's current location (the same point as in LaundryActivity)
    private static final LatLng CURRENT_LOCATION = new LatLng(26.3564625, 50.1774613);

    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Show the back arrow (←) in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // One marker per laundry; the laundry id is saved in the marker's tag
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        ArrayList<Laundry> laundries = dbHelper.getLaundries(null);
        for (int i = 0; i < laundries.size(); i++) {
            Laundry laundry = laundries.get(i);
            LatLng position = new LatLng(laundry.getLatitude(), laundry.getLongitude());
            Marker marker = mMap.addMarker(new MarkerOptions().position(position)
                    .title(laundry.getName() + "  ★ " + laundry.getRating())
                    .snippet(laundry.getServicesText()));
            if (marker != null) {
                marker.setTag(laundry.getId());
            }
        }

        // The user's current location: blue pin, so it looks different from the laundries
        mMap.addMarker(new MarkerOptions().position(CURRENT_LOCATION).title("Current location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(CURRENT_LOCATION, 12));

        // Tapping the marker's info window opens Laundry Details
        mMap.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(Marker marker) {
                Object tag = marker.getTag();
                if (tag != null) {
                    Intent intent = new Intent(MapActivity.this, LaundryDetailsActivity.class);
                    intent.putExtra(LaundryActivity.EXTRA_LAUNDRY_ID, (Integer) tag);
                    startActivity(intent);
                }
            }
        });
    }

    /** Back arrow in the app bar: close this screen and return to the previous one */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
