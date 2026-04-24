package com.walkingbuddy.matching_service.service;

import org.springframework.stereotype.Service;

@Service
public class LocationService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    public double calculateDistance(double lat1, double lng1,
                                    double lat2, double lng2) {

        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double lng1Rad = Math.toRadians(lng1);
        double lng2Rad = Math.toRadians(lng2);

        double deltaLat = lat2Rad - lat1Rad;
        double deltaLng = lng2Rad - lng1Rad;

        double a = Math.pow(Math.sin(deltaLat / 2), 2)
                + Math.cos(lat1Rad)
                * Math.cos(lat2Rad)
                * Math.pow(Math.sin(deltaLng / 2), 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distanceKm = EARTH_RADIUS_KM * c;

        return Math.round(distanceKm * 1000.0) / 1000.0;
    }

    public boolean isWithinRadius(double lat1, double lng1,
                                  double lat2, double lng2,
                                  double maxRadiusKm) {
        double distance = calculateDistance(lat1, lng1, lat2, lng2);
        return distance <= maxRadiusKm;
    }

    public double calculateCompatibilityScore(double distanceKm,
                                              long timeDiffMinutes,
                                              double maxDistanceKm,
                                              int maxTimeMinutes) {

        double distanceScore = Math.max(0,
                60.0 * (1.0 - (distanceKm / maxDistanceKm))
        );

        double timeScore = Math.max(0,
                40.0 * (1.0 - ((double) timeDiffMinutes / maxTimeMinutes))
        );

        double total = distanceScore + timeScore;
        return Math.round(total * 10.0) / 10.0;
    }

    public double kmToDegreesApprox(double km) {
        return km / 111.0;
    }
}