package com.example.miniproject;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;
import java.util.List;

public class GeofenceBroadcastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        GeofencingEvent geofencingEvent = GeofencingEvent.fromIntent(intent);

        if (geofencingEvent.hasError()) {
            Log.e("GeofenceReceiver", "Geofencing error: " + geofencingEvent.getErrorCode());
            return;
        }

        int geofenceTransition = geofencingEvent.getGeofenceTransition();
        List<Geofence> triggeringGeofences = geofencingEvent.getTriggeringGeofences();

        for (Geofence geofence : triggeringGeofences) {
            String locationName = geofence.getRequestId();

            switch (geofenceTransition) {
                case Geofence.GEOFENCE_TRANSITION_ENTER:
                    handleGeofenceEnter(context, locationName);
                    break;
                case Geofence.GEOFENCE_TRANSITION_EXIT:
                    handleGeofenceExit(context, locationName);
                    break;
            }
        }
    }

    private void handleGeofenceEnter(Context context, String locationName) {
        String message = "Welcome to " + locationName + "! Check out local travel deals.";
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();

        // Send broadcast
        BroadcastHelper.sendLocationUpdate(context, locationName);

        Log.d("GeofenceReceiver", "Entered: " + locationName);
    }

    private void handleGeofenceExit(Context context, String locationName) {
        String message = "You left " + locationName;
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        Log.d("GeofenceReceiver", "Exited: " + locationName);
    }
}