package pl.freight.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class GeoapifyRoutingTest {
    @Test
    void preservesWaypointOrderAndReturnsRouteEstimate() {
        var builder = RestClient.builder().requestInterceptor((request, body, execution) -> {
            assertThat(request.getURI().toASCIIString()).isEqualTo(
                    "https://api.geoapify.com/v1/routing"
                            + "?waypoints=51.2465%2C22.5684%7C51.5%2C21.5%7C52.2297%2C21.0122"
                            + "&mode=truck&units=metric&format=geojson&apiKey=test-key");
            var response = new MockClientHttpResponse("""
                    {"type":"FeatureCollection","features":[{
                        "type":"Feature","properties":{"distance":172450,"time":7480.5},
                        "geometry":{"type":"MultiLineString","coordinates":[
                            [[22.5684,51.2465],[21.5,51.5]],[[21.5,51.5],[21.0122,52.2297]]
                        ]}
                    }]}
                    """.getBytes(StandardCharsets.UTF_8), HttpStatus.OK);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return response;
        });

        var estimate = new GeoapifyService(builder, "test-key").calculateRoute(List.of(
                new RouteRequest.Waypoint(51.2465, 22.5684),
                new RouteRequest.Waypoint(51.5, 21.5),
                new RouteRequest.Waypoint(52.2297, 21.0122)));

        assertThat(estimate.distanceKilometers()).isEqualTo(172.45);
        assertThat(estimate.durationSeconds()).isEqualTo(7480.5);
        assertThat(estimate.geometry().path("type").asText()).isEqualTo("MultiLineString");
        assertThat(estimate.geometry().path("coordinates").size()).isEqualTo(2);
    }

    @Test
    void rejectsCoordinatesOutsideValidRange() {
        var service = new GeoapifyService(RestClient.builder(), "");

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.calculateRoute(List.of(
                        new RouteRequest.Waypoint(91.0, 22.0),
                        new RouteRequest.Waypoint(52.0, 21.0))))
                .satisfies(error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
