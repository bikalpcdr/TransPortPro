package com.transport.shared.utils;

import com.transport.shared.model.Location;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Slf4j
@Component
public class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double EARTH_RADIUS_MILES = 3959.0;

    /**
     * Calculate distance between two points using Haversine formula
     */
    public double calculateDistance(Location loc1, Location loc2) {
        if (loc1 == null || loc2 == null) {
            return 0.0;
        }

        double lat1 = Math.toRadians(loc1.getLatitude());
        double lon1 = Math.toRadians(loc1.getLongitude());
        double lat2 = Math.toRadians(loc2.getLatitude());
        double lon2 = Math.toRadians(loc2.getLongitude());

        double dlon = lon2 - lon1;
        double dlat = lat2 - lat1;

        double a = Math.pow(Math.sin(dlat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(dlon / 2), 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS_KM * c;

        log.debug("Distance calculated: {} km between locations", distance);
        return round(distance, 2);
    }

    /**
     * Calculate estimated travel time based on distance and speed
     */
    public double calculateEstimatedTime(double distanceKm, double averageSpeedKmh) {
        if (averageSpeedKmh <= 0) {
            averageSpeedKmh = 40.0; // Default city speed
        }
        return round(distanceKm / averageSpeedKmh * 60, 0); // Return in minutes
    }

    private double round(double value, int places) {
        double scale = Math.pow(10, places);
        return Math.round(value * scale) / scale;
    }
}
