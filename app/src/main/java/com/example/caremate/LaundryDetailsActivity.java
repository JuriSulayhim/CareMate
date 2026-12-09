package com.example.caremate;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

/** Displays details, map marker, actions, and rating for a laundry. */
public class LaundryDetailsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private Laundry laundry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laundry_details);

        // Show the back arrow (←) in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // get the data sent from Nearby Laundries
        Intent intent = getIntent();
        int laundryId = intent.getIntExtra(LaundryActivity.EXTRA_LAUNDRY_ID, -1);
        String distance = intent.getStringExtra(LaundryActivity.EXTRA_DISTANCE);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        laundry = dbHelper.getLaundry(laundryId);
        if (laundry == null) {
            finish();
            return;
        }

        TextView txtName = findViewById(R.id.txtName);
        TextView txtRating = findViewById(R.id.txtRating);
        TextView txtAddress = findViewById(R.id.txtAddress);
        TextView txtServices = findViewById(R.id.txtServices);
        Button btnCall = findViewById(R.id.btnCall);
        Button btnDirections = findViewById(R.id.btnDirections);
        Button btnShare = findViewById(R.id.btnShare);

        txtName.setText(laundry.getName());
        // The distance is sent from Nearby Laundries, but not from the map
        if (distance != null) {
            txtRating.setText("★ " + laundry.getRating() + " rating   ·   " + distance + " away");
        } else {
            txtRating.setText("★ " + laundry.getRating() + " rating");
        }
        txtAddress.setText(laundry.getAddress());

        String services = "";
        services += mark(laundry.isHandWash()) + " Hand wash\n";
        services += mark(laundry.isHandWash() || laundry.isDelicateCleaning()) + " Abaya care\n";
        services += mark(laundry.isDelicateCleaning()) + " Delicate fabrics\n";
        services += mark(laundry.isEmbellishmentCare()) + " Embellishment care\n";
        services += mark(laundry.isDryClean()) + " Dry clean";
        txtServices.setText(services);

        // Small map with a marker for this laundry
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // implicit intent - open the dialer with the number filled in
        btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (laundry.getPhone() == null || laundry.getPhone().isEmpty()) {
                    Toast.makeText(LaundryDetailsActivity.this, R.string.no_phone, Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + laundry.getPhone()));
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(LaundryDetailsActivity.this, R.string.no_app, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // implicit intent - Google Maps directions (no API key needed)
        btnDirections.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination="
                        + laundry.getLatitude() + "," + laundry.getLongitude());
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(LaundryDetailsActivity.this, R.string.no_app, Toast.LENGTH_SHORT).show();
                }
            }
        });


        // implicit intent - share the laundry's details (WhatsApp, email, ...)
        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = laundry.getName() + "\n"
                        + laundry.getAddress() + "\n"
                        + "★ " + laundry.getRating() + "\n"
                        + laundry.getServicesText() + "\n"
                        + "https://www.google.com/maps/search/?api=1&query="
                        + laundry.getLatitude() + "," + laundry.getLongitude();
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(intent, getString(R.string.share_using)));
            }
        });
    }

    private String mark(boolean available) {
        if (available) {
            return "✓";
        }
        return "✗";
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        LatLng position = new LatLng(laundry.getLatitude(), laundry.getLongitude());
        googleMap.addMarker(new MarkerOptions().position(position)
                .title(laundry.getName())
                .snippet(laundry.getServicesText()));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15));
    }

    /** Back arrow in the app bar: close this screen and return to the previous one */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
