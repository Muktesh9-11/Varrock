package com.example.miniproject;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Gravity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;
import org.osmdroid.views.overlay.compass.CompassOverlay;
import org.osmdroid.views.overlay.compass.InternalCompassOrientationProvider;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.IMyLocationConsumer;
import org.osmdroid.views.overlay.mylocation.IMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TravelMapActivity extends AppCompatActivity implements IMyLocationConsumer {
    private MapView mapView;
    private MyLocationNewOverlay myLocationOverlay;
    private LinearLayout llNearbyStationsContainer;
    private Button btnRefreshMap, btnBookTicket;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Location currentLocation;

    private GeofenceTransportManager geofenceManager;
    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;
    private static final int LOCATION_UPDATE_INTERVAL = 10000; // 10 seconds
    private static final int LOCATION_FASTEST_INTERVAL = 5000; // 5 seconds
    private static final double GEOFENCE_RADIUS_KM = 5.0; // 5km radius for nearby hubs

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // OSMDroid configuration
        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));

        File osmdroidCache = new File(getCacheDir(), "osmdroid");
        if (!osmdroidCache.exists()) {
            osmdroidCache.mkdirs();
        }
        Configuration.getInstance().setOsmdroidTileCache(osmdroidCache);
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_travel_map);

        requestPermissionsIfNecessary(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
        });

        // Initialize Geofence Manager
        geofenceManager = new GeofenceTransportManager();

        initializeViews();
        setupMap();
        setupClickListeners();
        startLocationUpdates();
    }

    private void initializeViews() {
        mapView = findViewById(R.id.map);
        llNearbyStationsContainer = findViewById(R.id.llNearbyStationsContainer);
        btnRefreshMap = findViewById(R.id.btnFindRoute);
        btnBookTicket = findViewById(R.id.btnBookTicket);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    private void setupMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.setMinZoomLevel(10.0);
        mapView.setMaxZoomLevel(19.0);
        mapView.getController().setZoom(16.0);

        // Setup location overlay
        myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), mapView);
        myLocationOverlay.enableMyLocation();
        myLocationOverlay.enableFollowLocation();

        // Set smaller location icon
        Bitmap personBitmap = getScaledBitmapFromVectorDrawable(R.drawable.ic_location_pin, 48, 48);
        if (personBitmap != null) {
            myLocationOverlay.setPersonIcon(personBitmap);
            myLocationOverlay.setPersonHotspot(personBitmap.getWidth() / 2, personBitmap.getHeight() / 2);
        }

        myLocationOverlay.runOnFirstFix(() -> {
            runOnUiThread(() -> {
                if (myLocationOverlay.getMyLocation() != null) {
                    currentLocation = new Location("GPS");
                    currentLocation.setLatitude(myLocationOverlay.getMyLocation().getLatitude());
                    currentLocation.setLongitude(myLocationOverlay.getMyLocation().getLongitude());

                    mapView.getController().animateTo(myLocationOverlay.getMyLocation());
                    findNearbyTransportHubs();
                    Toast.makeText(this, "Location acquired!", Toast.LENGTH_SHORT).show();
                    Log.d("TravelMapActivity", "First fix acquired. Centering map.");
                } else {
                    Log.w("TravelMapActivity", "First fix reported but getMyLocation is null.");
                    // Set default location (Mumbai Central) if GPS not available
                    setDefaultLocation();
                }
            });
        });

        mapView.getOverlays().add(myLocationOverlay);

        // Compass overlay
        CompassOverlay compassOverlay = new CompassOverlay(this, new InternalCompassOrientationProvider(this), mapView);
        compassOverlay.enableCompass();
        mapView.getOverlays().add(compassOverlay);
    }

    private void setDefaultLocation() {
        // Default to Mumbai Central if location not available
        GeoPoint defaultPoint = new GeoPoint(19.0650, 72.8409);
        mapView.getController().setCenter(defaultPoint);

        currentLocation = new Location("Default");
        currentLocation.setLatitude(19.0650);
        currentLocation.setLongitude(72.8409);

        findNearbyTransportHubs();
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setInterval(LOCATION_UPDATE_INTERVAL);
        locationRequest.setFastestInterval(LOCATION_FASTEST_INTERVAL);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    currentLocation = location;
                    updateNearbyHubsBasedOnLocation();
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
    }

    private void updateNearbyHubsBasedOnLocation() {
        if (currentLocation != null) {
            runOnUiThread(() -> {
                findNearbyTransportHubs();
            });
        }
    }

    private void centerMapOnCurrentLocation() {
        if (currentLocation != null) {
            GeoPoint currentPoint = new GeoPoint(currentLocation.getLatitude(), currentLocation.getLongitude());
            mapView.getController().animateTo(currentPoint);
            findNearbyTransportHubs();
            Toast.makeText(this, "Map centered on your location", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Current location not available yet. Please wait for GPS fix.", Toast.LENGTH_LONG).show();
            if (myLocationOverlay != null) {
                myLocationOverlay.enableMyLocation();
                myLocationOverlay.enableFollowLocation();
            }
        }
    }

    private void findNearbyTransportHubs() {
        // Remove existing markers (except location overlay)
        mapView.getOverlays().removeIf(overlay -> overlay instanceof Marker && overlay != myLocationOverlay);
        // Remove geofence circles
        mapView.getOverlays().removeIf(overlay -> overlay instanceof Polygon);

        List<TransportHub> nearbyHubs = new ArrayList<>();

        if (currentLocation != null) {
            // Generate dynamic transport hubs based on current location
            nearbyHubs = geofenceManager.generateNearbyTransportHubs(currentLocation);

            // Further filter by geofence radius and validate locations
            nearbyHubs = geofenceManager.filterHubsByGeofence(currentLocation, nearbyHubs, GEOFENCE_RADIUS_KM);

            // Remove any hubs that ended up in unrealistic locations
            nearbyHubs.removeIf(hub -> !isValidLocation(hub));
        }

        // Sort by distance
        nearbyHubs.sort((h1, h2) -> Double.compare(h1.getDistance(), h2.getDistance()));

        // Add markers to map
        for (TransportHub hub : nearbyHubs) {
            addTransportHubToMap(hub);
        }

        updateNearbyStationsList(nearbyHubs);
        mapView.invalidate();

        // Show geofence status
        showGeofenceStatus(nearbyHubs.size());
    }

    private boolean isValidLocation(TransportHub hub) {
        // Additional validation to ensure hubs are in realistic locations
        if (currentLocation == null) return true;

        Location hubLocation = new Location("hub");
        hubLocation.setLatitude(hub.getLatitude());
        hubLocation.setLongitude(hub.getLongitude());

        float distance = currentLocation.distanceTo(hubLocation);

        // Validate: hub should be within 7km (slightly more than geofence for safety)
        // and not have extreme coordinate changes
        return distance <= 7000 &&
                Math.abs(hub.getLatitude() - currentLocation.getLatitude()) < 0.08 &&
                Math.abs(hub.getLongitude() - currentLocation.getLongitude()) < 0.08;
    }

    private void addTransportHubToMap(TransportHub hub) {
        Marker marker = new Marker(mapView);
        marker.setPosition(new GeoPoint(hub.getLatitude(), hub.getLongitude()));
        marker.setTitle(hub.getName());
        marker.setSnippet(String.format("%.1f km away - %s", hub.getDistance(), hub.getDescription()));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

        int iconResId = getIconForTransportType(hub.getType());
        Drawable iconDrawable = ContextCompat.getDrawable(this, iconResId);
        marker.setIcon(iconDrawable);

        // Add subtle geofence circle (optional)
        if (hub.getDistance() > 3.0) { // Only show circles for farther hubs
            addGeofenceCircle(hub);
        }

        mapView.getOverlays().add(marker);
    }

    private int getIconForTransportType(String type) {
        switch (type) {
            case "railway":
                return R.drawable.baseline_train_24;
            case "airport":
                return R.drawable.baseline_flight_24;
            case "bus":
                return R.drawable.bus_svgrepo_com;
            default:
                return R.drawable.ic_marker_default;
        }
    }

    private void addGeofenceCircle(TransportHub hub) {
        // Create a circle around each hub to visualize geofence
        Polygon circle = createGeofenceCircle(
                new GeoPoint(hub.getLatitude(), hub.getLongitude()),
                GEOFENCE_RADIUS_KM
        );
        mapView.getOverlays().add(circle);
    }

    private Polygon createGeofenceCircle(GeoPoint center, double radiusKm) {
        List<GeoPoint> circlePoints = new ArrayList<>();
        int points = 36; // Number of points to make the circle smooth

        for (int i = 0; i < points; i++) {
            double angle = Math.toRadians(i * (360.0 / points));
            double lat = center.getLatitude() + (radiusKm / 111.32) * Math.cos(angle);
            double lon = center.getLongitude() + (radiusKm / (111.32 * Math.cos(Math.toRadians(center.getLatitude())))) * Math.sin(angle);
            circlePoints.add(new GeoPoint(lat, lon));
        }

        Polygon circle = new Polygon();
        circle.setPoints(circlePoints);
        circle.setStrokeColor(0x5567C6E8); // Semi-transparent blue
        circle.setStrokeWidth(2.0f);
        circle.setFillColor(0x2267C6E8);   // More transparent fill

        return circle;
    }

    private void showGeofenceStatus(int hubCount) {
        String status;
        if (currentLocation != null) {
            status = String.format("📍 Geofence Active - %d transport hubs within %.1fkm radius",
                    hubCount, GEOFENCE_RADIUS_KM);
        } else {
            status = "📍 Waiting for location...";
        }

        Toast.makeText(this, status, Toast.LENGTH_SHORT).show();
    }

    private void updateNearbyStationsList(List<TransportHub> nearbyHubs) {
        llNearbyStationsContainer.removeAllViews();

        if (nearbyHubs.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText("🚫 No transport hubs found within 5km radius\n\nMove around to discover nearby stations.");
            emptyView.setTextSize(14);
            emptyView.setGravity(Gravity.CENTER);
            emptyView.setPadding(0, 32, 0, 32);
            llNearbyStationsContainer.addView(emptyView);
            return;
        }

        for (TransportHub hub : nearbyHubs) {
            View hubItemView = LayoutInflater.from(this).inflate(R.layout.item_transport_hub, llNearbyStationsContainer, false);

            ImageView ivTransportIcon = hubItemView.findViewById(R.id.ivTransportIcon);
            TextView tvHubName = hubItemView.findViewById(R.id.tvHubName);
            TextView tvHubDistance = hubItemView.findViewById(R.id.tvHubDistance);
            TextView tvHubDescription = hubItemView.findViewById(R.id.tvHubDescription);
            TextView tvDistanceBadge = hubItemView.findViewById(R.id.tvDistanceBadge);

            // Set icon based on transport type
            ivTransportIcon.setImageResource(getIconForTransportType(hub.getType()));

            // Set hub details
            tvHubName.setText(hub.getName());
            tvHubDistance.setText(String.format("%.1f kilometers away", hub.getDistance()));
            tvHubDescription.setText(hub.getDescription());
            tvDistanceBadge.setText(String.format("%.1f km", hub.getDistance()));

            // Set click listener
            hubItemView.setOnClickListener(v -> {
                GeoPoint hubLocation = new GeoPoint(hub.getLatitude(), hub.getLongitude());
                mapView.getController().animateTo(hubLocation);
                Toast.makeText(TravelMapActivity.this, "Centered on " + hub.getName(), Toast.LENGTH_SHORT).show();
            });

            llNearbyStationsContainer.addView(hubItemView);
        }
    }

    private void setupClickListeners() {
        btnRefreshMap.setOnClickListener(v -> centerMapOnCurrentLocation());
        btnBookTicket.setOnClickListener(v -> {
            Intent intent = new Intent(TravelMapActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onLocationChanged(Location location, IMyLocationProvider source) {
        currentLocation = location;
        updateNearbyHubsBasedOnLocation();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Restart location updates if permission granted
                new Handler().postDelayed(() -> {
                    setupMap();
                    startLocationUpdates();
                }, 1000);
            }
        }
    }

    private void requestPermissionsIfNecessary(String[] permissions) {
        ArrayList<String> permissionsToRequest = new ArrayList<>();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }
        if (permissionsToRequest.size() > 0) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), REQUEST_PERMISSIONS_REQUEST_CODE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        if (fusedLocationClient != null && locationCallback != null) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    private Bitmap getScaledBitmapFromVectorDrawable(int drawableId, int width, int height) {
        Drawable drawable = ContextCompat.getDrawable(this, drawableId);
        if (drawable == null) return null;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    private Bitmap getBitmapFromVectorDrawable(int drawableId) {
        return getScaledBitmapFromVectorDrawable(drawableId, 48, 48);
    }
}