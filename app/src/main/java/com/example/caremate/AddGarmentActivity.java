package com.example.caremate;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Screen 3 - Add / Edit Clothing (FR1, FR2, FR3) */
public class AddGarmentActivity extends AppCompatActivity {

    private static final int PICK_PHOTO = 1;

    private DatabaseHelper dbHelper;
    private EditText editName, editType, editMaterial, editEmbellishment;
    private EditText editWash, editTemperature, editSpecialCare;
    private ImageView imgPhoto;

    private int garmentId = -1;       // -1 = adding a new garment, otherwise editing
    private String imagePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_clothing);

        // Show the back arrow (←) in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        editName = findViewById(R.id.editName);
        editType = findViewById(R.id.editType);
        editMaterial = findViewById(R.id.editMaterial);
        editEmbellishment = findViewById(R.id.editEmbellishment);
        editWash = findViewById(R.id.editWash);
        editTemperature = findViewById(R.id.editTemperature);
        editSpecialCare = findViewById(R.id.editSpecialCare);
        imgPhoto = findViewById(R.id.imgPhoto);

        Button btnPhoto = findViewById(R.id.btnPhoto);
        Button btnSuggest = findViewById(R.id.btnSuggest);
        Button btnSave = findViewById(R.id.btnSave);

        // Lecture 6: get the garment id sent from Care Details (only when editing)
        Intent intent = getIntent();
        garmentId = intent.getIntExtra(GarmentActivity.EXTRA_GARMENT_ID, -1);
        if (garmentId != -1) {
            setTitle(R.string.title_edit_clothing);
            fillForm(dbHelper.getGarment(garmentId));
        }

        btnPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickPhoto();
            }
        });

        btnSuggest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                suggestCare();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveGarment();
            }
        });
    }

    private void fillForm(Garment garment) {
        if (garment == null) {
            return;
        }
        editName.setText(garment.getName());
        editType.setText(garment.getType());
        editMaterial.setText(garment.getMaterial());
        editEmbellishment.setText(garment.getEmbellishment());
        editWash.setText(garment.getWashMethod());
        editTemperature.setText(garment.getTemperature());
        editSpecialCare.setText(garment.getSpecialCare());
        imagePath = garment.getImagePath();
        GarmentActivity.showPhoto(imgPhoto, garment);
    }

    /** FR3: read the care guide for this material from the database and fill the care fields */
    private void suggestCare() {
        String material = editMaterial.getText().toString().trim();
        String embellishment = editEmbellishment.getText().toString().trim();
        if (material.isEmpty()) {
            Toast.makeText(this, R.string.material_required, Toast.LENGTH_SHORT).show();
            return;
        }

        String wash = "Hand wash";
        String temperature = "30°C";
        String special = "Check the care label before washing.";

        CareGuide care = dbHelper.getCareGuide(material);
        if (care != null) {
            wash = care.getWashMethod();
            temperature = care.getTemperatureText();
            special = care.getSpecialCare();
        }

        // Embellishments (embroidery, beads, sequins): read their care guide too
        if (!embellishment.isEmpty() && !embellishment.equalsIgnoreCase("None")) {
            CareGuide extra = dbHelper.getEmbellishmentCare(embellishment);
            if (extra != null) {
                if (!wash.equals("Dry clean")) {
                    wash = extra.getWashMethod();
                    // use the colder of the two temperatures
                    if (care == null || extra.getTemperature() < care.getTemperature()) {
                        temperature = extra.getTemperatureText();
                    }
                }
                special = extra.getSpecialCare() + " " + special;
            }
        }

        editWash.setText(wash);
        editTemperature.setText(temperature);
        editSpecialCare.setText(special);
        Toast.makeText(this, R.string.care_suggested, Toast.LENGTH_SHORT).show();
    }

    private void saveGarment() {
        String name = editName.getText().toString().trim();
        if (name.isEmpty()) {
            editName.setError(getString(R.string.name_required));
            return;
        }

        String type = editType.getText().toString().trim();
        if (type.isEmpty()) {
            // Lecture 4: read the default type from the string-array resource
            String[] types = getResources().getStringArray(R.array.garment_types);
            type = types[0];
        }
        String embellishment = editEmbellishment.getText().toString().trim();
        if (embellishment.isEmpty()) {
            embellishment = "None";
        }

        Garment garment = new Garment(name, type,
                editMaterial.getText().toString().trim(),
                embellishment,
                editWash.getText().toString().trim(),
                editTemperature.getText().toString().trim(),
                editSpecialCare.getText().toString().trim(),
                imagePath);

        if (garmentId == -1) {
            // New garment: save it, then open its Care Details
            long newId = dbHelper.addGarment(garment);
            Intent intent = new Intent(AddGarmentActivity.this, CareDetailsActivity.class);
            intent.putExtra(GarmentActivity.EXTRA_GARMENT_ID, (int) newId);
            startActivity(intent);
        } else {
            garment.setId(garmentId);
            dbHelper.updateGarment(garment);
        }

        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        finish();   // close this screen and go back
    }

    // ------------------------------------------------------------------ optional photo

    /** Lecture 6: ACTION_PICK lets the user pick a photo from the gallery */
    private void pickPhoto() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        try {
            startActivityForResult(intent, PICK_PHOTO);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PHOTO && resultCode == RESULT_OK && data != null) {
            Uri photoUri = data.getData();
            String path = copyPhotoToAppFolder(photoUri);
            if (path == null) {
                Toast.makeText(this, R.string.photo_error, Toast.LENGTH_SHORT).show();
                return;
            }
            imagePath = path;
            Garment preview = new Garment();
            preview.setType(editType.getText().toString());
            preview.setImagePath(imagePath);
            GarmentActivity.showPhoto(imgPhoto, preview);
        }
    }

    /**
     * Lecture 8 (files): copy the picked photo into the app's own folder (getFilesDir()),
     * so the app can still open it later. Returns the file path, or null if it failed.
     */
    private String copyPhotoToAppFolder(Uri photoUri) {
        try {
            File file = new File(getFilesDir(), "garment_" + System.currentTimeMillis() + ".jpg");
            InputStream in = getContentResolver().openInputStream(photoUri);
            FileOutputStream out = new FileOutputStream(file);
            byte[] buffer = new byte[4096];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
            out.flush();
            out.close();
            in.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Back arrow in the app bar: close this screen and return to the previous one */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
