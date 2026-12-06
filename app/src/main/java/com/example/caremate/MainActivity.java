package com.example.caremate;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/** Screen 1 - Home */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView txtReminder;
    private TextView txtRecent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        txtReminder = findViewById(R.id.txtReminder);
        txtRecent = findViewById(R.id.txtRecent);

        Button btnMyClothes = findViewById(R.id.btnMyClothes);
        Button btnFindLaundry = findViewById(R.id.btnFindLaundry);
        Button btnCareGuide = findViewById(R.id.btnCareGuide);
        Button btnNearby = findViewById(R.id.btnNearby);

        // Lecture 6: explicit intents start our own activities
        btnMyClothes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, GarmentActivity.class);
                startActivity(intent);
            }
        });

        btnFindLaundry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LaundryActivity.class);
                startActivity(intent);
            }
        });

        btnCareGuide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CareGuideActivity.class);
                startActivity(intent);
            }
        });

        // Lecture 6 + 12-13: implicit intent opens the Google Maps app to search for laundries nearby
        btnNearby.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri uri = Uri.parse("geo:0,0?q=laundry");
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, R.string.no_app, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Lecture 5: onResume runs every time we come back to this screen, so the data is always fresh
    @Override
    protected void onResume() {
        super.onResume();
        showReminder();
    }

    private void showReminder() {
        ArrayList<Garment> garments = dbHelper.getAllGarments();
        if (garments.isEmpty()) {
            txtReminder.setText(R.string.no_reminder);
            txtRecent.setText(R.string.nothing_yet);
            return;
        }

        // Recently added = the first one (the list is newest first)
        Garment recent = garments.get(0);
        txtRecent.setText(recent.getName() + "\n" + recent.getType() + " · " + recent.getMaterial());

        // Reminder = the first delicate garment, otherwise the most recent one
        Garment reminder = recent;
        for (int i = 0; i < garments.size(); i++) {
            if (garments.get(i).isDelicate()) {
                reminder = garments.get(i);
                break;
            }
        }
        // Dry cleaning has no temperature, so only show the temperature for washing
        String text = "Your " + reminder.getName() + " needs: " + reminder.getWashMethod();
        if (!reminder.getWashMethod().equalsIgnoreCase("Dry clean")) {
            text = text + " at " + reminder.getTemperature();
        }
        txtReminder.setText(text);
    }

    // Lecture 2: options menu in the app bar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // if/else instead of switch: in new Android Studio versions R.id values are not constants
        int id = item.getItemId();
        if (id == R.id.option_my_clothes) {
            startActivity(new Intent(this, GarmentActivity.class));
            return true;
        } else if (id == R.id.option_nearby) {
            startActivity(new Intent(this, LaundryActivity.class));
            return true;
        } else if (id == R.id.option_care_guide) {
            startActivity(new Intent(this, CareGuideActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
