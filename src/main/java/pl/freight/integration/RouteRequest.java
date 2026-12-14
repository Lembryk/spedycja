package pl.freight.integration;

import java.util.List;

public record RouteRequest(List<Waypoint> waypoints) {
    public record Waypoint(Double latitude, Double longitude) {
        boolean isValid() {
            return latitude != null && longitude != null
                    && Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180;
        }

        String toGeoapifyParameter() {
            return latitude + "," + longitude;
        }
    }
}
