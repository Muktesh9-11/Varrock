package com.example.miniproject;

import android.location.Location;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GeofenceTransportManager {
    private static final String TAG = "GeofenceTransportManager";
    private static final double EARTH_RADIUS_KM = 6371.0;

    private Random random;

    public GeofenceTransportManager() {
        this.random = new Random();
    }

    public List<TransportHub> generateNearbyTransportHubs(Location userLocation) {
        List<TransportHub> nearbyHubs = new ArrayList<>();

        if (userLocation == null) {
            return nearbyHubs;
        }

        // Generate realistic transport hubs based on urban planning patterns
        int hubCount = 3 + random.nextInt(5); // 3-7 random hubs (more realistic)

        for (int i = 0; i < hubCount; i++) {
            TransportHub hub = generateRealisticTransportHub(userLocation, i);
            if (hub != null && isOnLand(userLocation, hub)) {
                nearbyHubs.add(hub);
            }
        }

        Log.d(TAG, "Generated " + nearbyHubs.size() + " realistic transport hubs");
        return nearbyHubs;
    }

    private TransportHub generateRealisticTransportHub(Location userLocation, int index) {
        // Use realistic distance distribution (closer hubs are more common)
        double distanceKm = getRealisticDistance();

        // Use realistic bearing (prefer directions along transportation corridors)
        double bearing = getRealisticBearing();

        // Calculate coordinates using proper geodesic calculation
        double[] newCoords = calculateRealisticDestination(
                userLocation.getLatitude(),
                userLocation.getLongitude(),
                distanceKm,
                bearing
        );

        double lat = newCoords[0];
        double lng = newCoords[1];

        // Generate realistic transport type based on urban density
        String type = getRealisticTransportType(distanceKm);

        // Generate realistic hub details
        String name = generateRealisticHubName(type, index, userLocation);
        String description = generateRealisticDescription(type, distanceKm);

        // Create hub and calculate actual distance
        TransportHub hub = new TransportHub(name, lat, lng, type, description);

        Location hubLocation = new Location("hub");
        hubLocation.setLatitude(lat);
        hubLocation.setLongitude(lng);
        float actualDistance = userLocation.distanceTo(hubLocation) / 1000;
        hub.setDistance(actualDistance);

        return hub;
    }

    private double getRealisticDistance() {
        // Realistic distance distribution - most hubs within 2km, some up to 5km
        double rand = random.nextDouble();
        if (rand < 0.6) {
            return 0.5 + (random.nextDouble() * 1.5); // 0.5-2km (60% probability)
        } else if (rand < 0.9) {
            return 2.0 + (random.nextDouble() * 2.0); // 2-4km (30% probability)
        } else {
            return 4.0 + (random.nextDouble() * 1.0); // 4-5km (10% probability)
        }
    }

    private double getRealisticBearing() {
        // Prefer cardinal and ordinal directions (more realistic for urban planning)
        double[] preferredBearings = {0, 45, 90, 135, 180, 225, 270, 315};
        if (random.nextDouble() < 0.7) { // 70% chance for preferred directions
            return preferredBearings[random.nextInt(preferredBearings.length)];
        } else {
            return random.nextDouble() * 360; // 30% chance for random direction
        }
    }

    private double[] calculateRealisticDestination(double startLat, double startLng, double distanceKm, double bearing) {
        double angularDistance = distanceKm / EARTH_RADIUS_KM;
        double bearingRad = Math.toRadians(bearing);

        double startLatRad = Math.toRadians(startLat);
        double startLngRad = Math.toRadians(startLng);

        double destLatRad = Math.asin(
                Math.sin(startLatRad) * Math.cos(angularDistance) +
                        Math.cos(startLatRad) * Math.sin(angularDistance) * Math.cos(bearingRad)
        );

        double destLngRad = startLngRad + Math.atan2(
                Math.sin(bearingRad) * Math.sin(angularDistance) * Math.cos(startLatRad),
                Math.cos(angularDistance) - Math.sin(startLatRad) * Math.sin(destLatRad)
        );

        // Normalize coordinates
        double destLat = Math.toDegrees(destLatRad);
        double destLng = Math.toDegrees(destLngRad);

        // Ensure longitude is within [-180, 180]
        destLng = (destLng + 540) % 360 - 180;

        return new double[]{destLat, destLng};
    }

    private String getRealisticTransportType(double distance) {
        // Realistic transport type distribution based on distance
        double rand = random.nextDouble();

        if (distance < 1.0) {
            // Very close - mostly buses, some railways
            if (rand < 0.7) return "bus";
            else return "railway";
        } else if (distance < 3.0) {
            // Medium distance - mix of all types
            if (rand < 0.5) return "bus";
            else if (rand < 0.8) return "railway";
            else return "airport";
        } else {
            // Far distance - mostly railways, some airports
            if (rand < 0.6) return "railway";
            else if (rand < 0.9) return "airport";
            else return "bus";
        }
    }

    private String generateRealisticHubName(String type, int index, Location userLocation) {
        String[] areaSuffixes = {"North", "South", "East", "West", "Central", "City", "Main"};
        String area = areaSuffixes[random.nextInt(areaSuffixes.length)];

        switch (type) {
            case "railway":
                String[] stationTypes = {"Station", "Junction", "Terminal", "Railway Station"};
                return area + " " + stationTypes[random.nextInt(stationTypes.length)];

            case "bus":
                String[] busTypes = {"Bus Stand", "Bus Terminal", "Bus Station", "Bus Depot"};
                return area + " " + busTypes[random.nextInt(busTypes.length)];

            case "airport":
                String[] airportTypes = {"Airport", "International Airport", "Airport Terminal"};
                return getCityName(userLocation) + " " + airportTypes[random.nextInt(airportTypes.length)];

            default:
                return area + " Transport Hub";
        }
    }

    private String getCityName(Location location) {
        // Simple city name based on coordinates
        String[] cityNames = {"City", "Metro", "Urban", "Downtown"};
        return cityNames[random.nextInt(cityNames.length)];
    }

    private String generateRealisticDescription(String type, double distance) {
        switch (type) {
            case "railway":
                if (distance < 2.0) {
                    return "Local and suburban train services";
                } else {
                    return "Intercity and express train services";
                }

            case "bus":
                if (distance < 1.5) {
                    return "Local bus services and shuttle buses";
                } else {
                    return "Interstate and long-distance bus services";
                }

            case "airport":
                if (distance < 3.0) {
                    return "Domestic and regional flights";
                } else {
                    return "International and domestic flight services";
                }

            default:
                return "Public transportation facility";
        }
    }

    private boolean isOnLand(Location userLocation, TransportHub hub) {
        // Simple land detection - ensure hub is not too far from user location
        Location hubLocation = new Location("hub");
        hubLocation.setLatitude(hub.getLatitude());
        hubLocation.setLongitude(hub.getLongitude());

        float distance = userLocation.distanceTo(hubLocation);

        // Basic check: if the generated point is within reasonable distance
        return distance < 10000 && // Within 10km
                Math.abs(hub.getLatitude() - userLocation.getLatitude()) < 0.1 && // Within 0.1 degrees lat
                Math.abs(hub.getLongitude() - userLocation.getLongitude()) < 0.1; // Within 0.1 degrees lng
    }

    public boolean isWithinGeofence(Location userLocation, TransportHub hub, double radiusKm) {
        if (userLocation == null || hub == null) return false;

        Location hubLocation = new Location("hub");
        hubLocation.setLatitude(hub.getLatitude());
        hubLocation.setLongitude(hub.getLongitude());

        float distance = userLocation.distanceTo(hubLocation) / 1000; // Convert to km
        hub.setDistance(distance);

        return distance <= radiusKm;
    }

    public List<TransportHub> filterHubsByGeofence(Location userLocation, List<TransportHub> allHubs, double radiusKm) {
        List<TransportHub> filteredHubs = new ArrayList<>();

        for (TransportHub hub : allHubs) {
            if (isWithinGeofence(userLocation, hub, radiusKm)) {
                filteredHubs.add(hub);
            }
        }

        return filteredHubs;
    }
}