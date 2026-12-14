package pl.freight.integration;

import com.fasterxml.jackson.databind.JsonNode;

public record RouteEstimate(double distanceKilometers, double durationSeconds, JsonNode geometry) {
}
