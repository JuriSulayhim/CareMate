package com.example.caremate;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/** Displays fabric and embellishment care instructions from the database. */
public class CareGuideActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_care_guide);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        LinearLayout guideList = findViewById(R.id.guideList);
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        ArrayList<CareGuide> guides = dbHelper.getAllCareGuides();

        for (int i = 0; i < guides.size(); i++) {
            CareGuide care = guides.get(i);
            View card = getLayoutInflater().inflate(R.layout.item_care_guide, guideList, false);
            TextView txtMaterial = card.findViewById(R.id.txtMaterial);
            TextView txtWash = card.findViewById(R.id.txtWash);
            TextView txtTemp = card.findViewById(R.id.txtTemp);
            TextView txtSpecialCare = card.findViewById(R.id.txtSpecialCare);

            // Embellishment rows store "Any" as the material, so display the embellishment name instead.
            if ("Any".equals(care.getMaterial())) {
                txtMaterial.setText(care.getEmbellishment());
            } else {
                txtMaterial.setText(care.getMaterial());
            }
            txtWash.setText(care.getWashMethod());
            txtTemp.setText(care.getTemperatureText());
            txtSpecialCare.setText(care.getSpecialCare());
            guideList.addView(card);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
