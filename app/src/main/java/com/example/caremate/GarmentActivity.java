package com.example.caremate;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/** Displays the user's saved garments. */
public class GarmentActivity extends AppCompatActivity {

    // Key used to send the garment id to other screens
    public static final String EXTRA_GARMENT_ID = "garment_id";

    // Key used to send the garment name back from Add Clothing
    public static final String EXTRA_GARMENT_NAME = "garment_name";

    private DatabaseHelper dbHelper;
    private LinearLayout garmentList;
    private TextView txtEmpty;

    // used to open Add Clothing and get its result back
    private ActivityResultLauncher<Intent> addGarmentLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_clothes);

        // Show the back arrow (←) in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        garmentList = findViewById(R.id.garmentList);
        txtEmpty = findViewById(R.id.txtEmpty);

        // runs when Add Clothing sends back a result
        addGarmentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            String name = result.getData().getStringExtra(EXTRA_GARMENT_NAME);
                            Toast.makeText(GarmentActivity.this, name + " saved", Toast.LENGTH_SHORT).show();

                            // a new garment sends its id so we open its Care Details
                            int newId = result.getData().getIntExtra(EXTRA_GARMENT_ID, -1);
                            if (newId != -1) {
                                Intent intent = new Intent(GarmentActivity.this, CareDetailsActivity.class);
                                intent.putExtra(EXTRA_GARMENT_ID, newId);
                                startActivity(intent);
                            }
                        }
                    }
                });

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GarmentActivity.this, AddGarmentActivity.class);
                addGarmentLauncher.launch(intent);
            }
        });
    }

    // Reload the list every time the screen is shown (after adding, editing or deleting)
    @Override
    protected void onResume() {
        super.onResume();
        showGarments();
    }

    // Load all garments from the database and show one row for each
    private void showGarments() {
        garmentList.removeAllViews();
        ArrayList<Garment> garments = dbHelper.getAllGarments();

        // Show the empty message only when there are no garments

        if (garments.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
        } else {
            txtEmpty.setVisibility(View.GONE);
        }

        for (int i = 0; i < garments.size(); i++) {
            final Garment garment = garments.get(i);

            // Create one row from item_garment.xml
            View row = getLayoutInflater().inflate(R.layout.item_garment, garmentList, false);
            TextView txtName = row.findViewById(R.id.txtName);
            TextView txtInfo = row.findViewById(R.id.txtInfo);
            TextView txtWash = row.findViewById(R.id.txtWash);
            ImageView imgGarment = row.findViewById(R.id.imgGarment);

            txtName.setText(garment.getName());
            txtInfo.setText(garment.getType() + " · " + garment.getMaterial());

            // Add a Delicate warning for delicate garments
            if (garment.isDelicate()) {
                txtWash.setText(getString(R.string.delicate_warning) + " · " + garment.getWashMethod());
            } else {
                txtWash.setText(garment.getWashMethod());
            }
            showPhoto(imgGarment, garment);

            // Tap a row to open its Care Details, sending the garment id with the intent
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(GarmentActivity.this, CareDetailsActivity.class);
                    intent.putExtra(EXTRA_GARMENT_ID, garment.getId());
                    startActivity(intent);
                }
            });

            garmentList.addView(row);
        }
    }

    /** Shows the garment photo, or a colour box if there is no photo. Also used by CareDetailsActivity. */
    public static void showPhoto(ImageView imageView, Garment garment) {
        String path = garment.getImagePath();
        if (path != null && !path.isEmpty()) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 4;   // load a smaller copy so big photos don't use too much memory
            Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
                return;
            }
        }
        imageView.setImageBitmap(null);
        imageView.setBackgroundResource(garment.getColorRes());
    }

    /** Back arrow in the app bar: close this screen and return to the previous one */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}