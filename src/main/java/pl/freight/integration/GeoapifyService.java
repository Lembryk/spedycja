package pl.freight.integration;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GeoapifyService {
    private final RestClient restClient;
    private final String apiKey;

    public GeoapifyService(RestClient.Builder builder, @Value("${geoapify.api-key}") String apiKey) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = builder.baseUrl("https://api.geoapify.com")
                .requestFactory(requestFactory)
                .build();
        this.apiKey = apiKey;
    }

    public List<AddressSuggestion> getSuggestions(String text) {
        String query = text.strip();
        if (query.length() < 3 || query.length() > 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Address text must contain between 3 and 200 characters");
        }
        requireApiKey();

        GeoapifyResponse response;
        try {
            response = restClient.get()
                    .uri(uri -> uri.path("/v1/geocode/autocomplete")
                            .queryParam("text", "{text}")
                            .queryParam("lang", "pl")
                            .queryParam("limit", 5)
                            .queryParam("format", "json")
                            .queryParam("apiKey", "{key}")
                            .build(query, apiKey))
                    .retrieve()
                    .body(GeoapifyResponse.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Geoapify request failed");
        }
        if (response == null || response.results() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response from Geoapify");
        }
        return response.results().stream().map(GeoapifyResult::toSuggestion).toList();
    }

    public RouteEstimate calculateRoute(List<RouteRequest.Waypoint> waypoints) {
        if (waypoints == null || waypoints.size() < 2
                || waypoints.stream().anyMatch(point -> point == null || !point.isValid())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide at least two valid waypoints");
        }
        requireApiKey();
        String coordinates = waypoints.stream()
                .map(RouteRequest.Waypoint::toGeoapifyParameter)
                .collect(Collectors.joining("|"));

        RoutingResponse response;
        try {
            response = restClient.get()
                    .uri(uri -> uri.path("/v1/routing")
                            .queryParam("waypoints", "{waypoints}")
                            .queryParam("mode", "truck")
                            .queryParam("units", "metric")
                            .queryParam("format", "geojson")
                            .queryParam("apiKey", "{key}")
                            .build(coordinates, apiKey))
                    .retrieve()
                    .body(RoutingResponse.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Geoapify request failed");
        }
        if (response == null || response.features() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response from Geoapify");
        }
        if (response.features().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No route found");
        }
        RouteFeature feature = response.features().getFirst();
        if (feature == null || feature.properties() == null || !feature.properties().isValid()
                || feature.geometry() == null || !feature.geometry().isObject()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response from Geoapify");
        }
        return new RouteEstimate(feature.properties().distance() / 1000, feature.properties().time(), feature.geometry());
    }

    private void requireApiKey() {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Geoapify API key is not configured");
        }
    }

    private record RoutingResponse(List<RouteFeature> features) {
    }

    private record RouteFeature(RouteProperties properties, JsonNode geometry) {
    }

    private record RouteProperties(Double distance, Double time) {
        private boolean isValid() {
            return distance != null && Double.isFinite(distance) && distance >= 0
                    && time != null && Double.isFinite(time) && time >= 0;
        }
    }

    private record GeoapifyResponse(List<GeoapifyResult> results) {
    }

    private record GeoapifyResult(
            String formatted,
            String city,
            String street,
            @JsonProperty("housenumber") String houseNumber,
            @JsonProperty("postcode") String postalCode,
            @JsonProperty("country_code") String countryCode,
            Double lat,
            Double lon
    ) {
        private AddressSuggestion toSuggestion() {
            return new AddressSuggestion(formatted, city, street, houseNumber, postalCode, countryCode, lat, lon);
        }
    }
}
