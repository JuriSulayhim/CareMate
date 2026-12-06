package com.example.caremate;

import android.os.Bundle;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/** Care Guide (FR4): shows the care_guide table as a TableLayout */
public class CareGuideActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_care_guide);

        // Show the back arrow (←) in the app bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TableLayout tableGuide = findViewById(R.id.tableGuide);
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        ArrayList<CareGuide> guides = dbHelper.getAllCareGuides();

        // Lecture 2 + 5: create the rows in Java (programmatic approach)
        for (int i = 0; i < guides.size(); i++) {
            CareGuide care = guides.get(i);
            TableRow row = new TableRow(this);
            if (i % 2 == 0) {
                row.setBackgroundResource(R.color.white);
            }
            // Embellishment rows have material "Any", so show the embellishment name instead
            if (care.getMaterial().equals("Any")) {
                row.addView(makeCell(care.getEmbellishment()));
            } else {
                row.addView(makeCell(care.getMaterial()));
            }
            row.addView(makeCell(care.getWashMethod()));
            row.addView(makeCell(care.getTemperatureText()));
            row.addView(makeCell(care.getSpecialCare()));
            tableGuide.addView(row);
        }
    }

    private TextView makeCell(String text) {
        TextView cell = new TextView(this);
        cell.setText(text);
        cell.setPadding(16, 16, 16, 16);
        cell.setTextColor(getResources().getColor(R.color.text_dark));
        return cell;
    }

    /** Back arrow in the app bar: close this screen and return to the previous one */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
