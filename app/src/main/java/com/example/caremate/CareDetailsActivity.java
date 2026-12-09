package com.example.caremate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** Displays care details and actions for a selected garment. */
public class CareDetailsActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private int garmentId;
    private Garment garment;
    private ImageView imgGarment;
    private TextView txtName, txtMaterial, txtDelicate, txtWash, txtTemperature;
    private TextView txtEmbellishment, txtSpecialCare;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_care_details);

        // Show the back arrow in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        // read the garment id that was sent with the intent
        garmentId = getIntent().getIntExtra(GarmentActivity.EXTRA_GARMENT_ID, -1);

        imgGarment = findViewById(R.id.imgGarment);
        txtName = findViewById(R.id.txtName);
        txtMaterial = findViewById(R.id.txtMaterial);
        txtDelicate = findViewById(R.id.txtDelicate);
        txtWash = findViewById(R.id.txtWash);
        txtTemperature = findViewById(R.id.txtTemperature);
        txtEmbellishment = findViewById(R.id.txtEmbellishment);
        txtSpecialCare = findViewById(R.id.txtSpecialCare);

        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnShareCare = findViewById(R.id.btnShareCare);
        Button btnFindLaundry = findViewById(R.id.btnFindLaundry);

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CareDetailsActivity.this, AddGarmentActivity.class);
                intent.putExtra(GarmentActivity.EXTRA_GARMENT_ID, garmentId);
                startActivity(intent);
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dbHelper.deleteGarment(garmentId);
                Toast.makeText(CareDetailsActivity.this, R.string.deleted, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // Open Nearby Laundries already filtered by the service this garment needs
        btnFindLaundry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CareDetailsActivity.this, LaundryActivity.class);
                intent.putExtra(LaundryActivity.EXTRA_SERVICE, getNeededService());
                startActivity(intent);
            }
        });

        btnShareCare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareCareInstructions();
            }
        });
    }

    // reload in onResume so changes made in Edit are shown when we come back
    @Override
    protected void onResume() {
        super.onResume();
        garment = dbHelper.getGarment(garmentId);
        if (garment == null) {
            finish();   // the garment was deleted
            return;
        }
        showGarment();
    }

    private void showGarment() {
        txtName.setText(garment.getName());
        txtMaterial.setText(garment.getType() + " · " + garment.getMaterial());
        txtWash.setText(garment.getWashMethod());
        txtTemperature.setText(garment.getTemperature());
        txtEmbellishment.setText(garment.getEmbellishment());
        txtSpecialCare.setText(garment.getSpecialCare());
        GarmentActivity.showPhoto(imgGarment, garment);

        if (garment.isDelicate()) {
            txtDelicate.setVisibility(View.VISIBLE);
        } else {
            txtDelicate.setVisibility(View.GONE);
        }
    }

    /** The laundry service column this garment needs, or null for any laundry */
    private String getNeededService() {
        String wash = garment.getWashMethod();
        String embellishment = garment.getEmbellishment();
        if (wash.equalsIgnoreCase("Dry clean")) {
            return DatabaseHelper.COL_DRY_CLEAN;
        } else if (!embellishment.isEmpty() && !embellishment.equalsIgnoreCase("None")) {
            return DatabaseHelper.COL_EMBELLISHMENT_CARE;
        } else if (wash.equalsIgnoreCase("Hand wash")) {
            return DatabaseHelper.COL_HAND_WASH;
        } else if (garment.isDelicate()) {
            return DatabaseHelper.COL_DELICATE;
        }
        return null;
    }

    /** Shares the selected garment's care instructions via a plain-text chooser. */
    private void shareCareInstructions() {
        if (garment == null) {
            return;
        }

        StringBuilder text = new StringBuilder();
        text.append(garment.getName());
        if (garment.getType() != null && !garment.getType().isEmpty()
                && garment.getMaterial() != null && !garment.getMaterial().isEmpty()) {
            text.append(" (").append(garment.getType()).append(" · ").append(garment.getMaterial()).append(")");
        }
        if (garment.getWashMethod() != null && !garment.getWashMethod().isEmpty()) {
            text.append("\n").append(getString(R.string.wash_method)).append(": ").append(garment.getWashMethod());
        }
        if (garment.getTemperature() != null && !garment.getTemperature().isEmpty()) {
            text.append("\n").append(getString(R.string.temperature)).append(": ").append(garment.getTemperature());
        }
        if (garment.getSpecialCare() != null && !garment.getSpecialCare().isEmpty()) {
            text.append("\n").append(getString(R.string.special_care)).append(": ").append(garment.getSpecialCare());
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text.toString());
        startActivity(Intent.createChooser(intent, getString(R.string.share_using)));
    }

    /** Back arrow in the app bar: close this screen and return to the previous one */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
