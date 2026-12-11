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

/**
 * Allows adding a new garment or editing an existing one.
 * Opens in edit mode when a garment ID is passed in the intent.
 */
public class AddGarmentActivity extends AppCompatActivity {

    // request code for the gallery
    private static final int PICK_PHOTO = 1;

    private DatabaseHelper dbHelper;

    // views from the layout
    private EditText editName, editType, editMaterial, editEmbellishment;
    private EditText editWash, editTemperature, editSpecialCare;
    private ImageView imgPhoto;

    private int garmentId = -1;       // -1 means a new garment
    private String imagePath = "";   // saved photo path

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_clothing);

        // show the back arrow in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // link the fields with the layout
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

        // if we came from Care Details we get the id of the garment to edit
        Intent intent = getIntent();
        garmentId = intent.getIntExtra(GarmentActivity.EXTRA_GARMENT_ID, -1);
        if (garmentId != -1) {
            setTitle(R.string.title_edit_clothing);
            fillForm(dbHelper.getGarment(garmentId));
        }

        // what each button does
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

    /** Puts the saved garment data in the form */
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

    /** Fills care recommendations from the database for the entered material and embellishment. */
    private void suggestCare() {
        String material = editMaterial.getText().toString().trim();
        String embellishment = editEmbellishment.getText().toString().trim();
        if (material.isEmpty()) {
            Toast.makeText(this, R.string.material_required, Toast.LENGTH_SHORT).show();
            return;
        }

        // default values if the material is not in the database
        String wash = "Hand wash";
        String temperature = "30°C";
        String special = "Check the care label before washing.";

        // get the care for the material from the database
        CareGuide care = dbHelper.getCareGuide(material);
        if (care != null) {
            wash = care.getWashMethod();
            temperature = care.getTemperatureText();
            special = care.getSpecialCare();
        }

        // embellished clothes also get the care of the embellishment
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

    /** Checks the form then saves the garment */
    private void saveGarment() {
        // the name must not be empty
        String name = editName.getText().toString().trim();
        if (name.isEmpty()) {
            editName.setError(getString(R.string.name_required));
            return;
        }

        String type = editType.getText().toString().trim();
        if (type.isEmpty()) {
            // use the first type in the list if the user left it empty
            String[] types = getResources().getStringArray(R.array.garment_types);
            type = types[0];
        }
        String embellishment = editEmbellishment.getText().toString().trim();
        // if there is no embellishment write None
        if (embellishment.isEmpty()) {
            embellishment = "None";
        }

        // create the garment from the form
        Garment garment = new Garment(name, type,
                editMaterial.getText().toString().trim(),
                embellishment,
                editWash.getText().toString().trim(),
                editTemperature.getText().toString().trim(),
                editSpecialCare.getText().toString().trim(),
                imagePath);

        // the result that goes back to the screen that opened this one
        Intent result = new Intent();
        result.putExtra(GarmentActivity.EXTRA_GARMENT_NAME, name);

        if (garmentId == -1) {
            // new garment so save it and send its id back to open Care Details
            long newId = dbHelper.addGarment(garment);
            result.putExtra(GarmentActivity.EXTRA_GARMENT_ID, (int) newId);
        } else {
            // editing so keep the same id
            garment.setId(garmentId);
            dbHelper.updateGarment(garment);
            // edit mode has no launcher so show the message here
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK, result);
        finish();   // close this screen and go back
    }

    // photo part

    /** Opens the gallery to choose a photo */
    private void pickPhoto() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        try {
            startActivityForResult(intent, PICK_PHOTO);
        } catch (ActivityNotFoundException e) {
            // no gallery app found
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }

    /** Runs when the user comes back from the gallery */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PHOTO && resultCode == RESULT_OK && data != null) {
            // copy the photo to the app then show it
            Uri photoUri = data.getData();
            String path = copyPhotoToAppFolder(photoUri);
            if (path == null) {
                Toast.makeText(this, R.string.photo_error, Toast.LENGTH_SHORT).show();
                return;
            }
            imagePath = path;
            // temporary garment just to show the photo
            Garment preview = new Garment();
            preview.setType(editType.getText().toString());
            preview.setImagePath(imagePath);
            GarmentActivity.showPhoto(imgPhoto, preview);
        }
    }

    /** Copies the photo into the app folder so it is still there later and returns its path or null if it fails */
    private String copyPhotoToAppFolder(Uri photoUri) {
        try {
            File file = new File(getFilesDir(), "garment_" + System.currentTimeMillis() + ".jpg");
            // open the chosen photo and create the new file
            InputStream in = getContentResolver().openInputStream(photoUri);
            FileOutputStream out = new FileOutputStream(file);
            // copy it piece by piece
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