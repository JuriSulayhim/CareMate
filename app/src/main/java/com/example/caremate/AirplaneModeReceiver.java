package com.example.caremate;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * Lecture 10-11: Broadcast Receiver.
 * Registered dynamically in LaundryActivity (onResume / onPause).
 * The map needs the internet, so we tell the user when airplane mode changes.
 */
public class AirplaneModeReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) {
            boolean isOn = intent.getBooleanExtra("state", false);
            if (isOn) {
                Toast.makeText(context, R.string.airplane_on, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(context, R.string.airplane_off, Toast.LENGTH_SHORT).show();
            }
        }
    }
}
