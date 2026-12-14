package pl.freight.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class GeoapifyServiceTest {
    @Test
    void encodesQueryAndMapsResponse() {
        RestClient.Builder builder = RestClient.builder().requestInterceptor((request, body, execution) -> {
            assertThat(request.getURI().toASCIIString()).isEqualTo(
                    "https://api.geoapify.com/v1/geocode/autocomplete"
                            + "?text=%C5%81%C3%B3d%C5%BA%20%26%20Piotrkowska&lang=pl&limit=5&format=json&apiKey=test-key");
            var response = new MockClientHttpResponse("""
                    {"results":[{"formatted":"Piotrkowska 1, Łódź","city":"Łódź","street":"Piotrkowska",
                      "housenumber":"1","postcode":"90-001","country_code":"pl","lat":51.77,"lon":19.45,
                      "result_type":"building"}]}
                    """.getBytes(StandardCharsets.UTF_8), HttpStatus.OK);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return response;
        });

        assertThat(new GeoapifyService(builder, "test-key").getSuggestions(" Łódź & Piotrkowska "))
                .singleElement().satisfies(suggestion -> {
                    assertThat(suggestion.formattedAddress()).isEqualTo("Piotrkowska 1, Łódź");
                    assertThat(suggestion.countryCode()).isEqualTo("pl");
                    assertThat(suggestion.latitude()).isEqualTo(51.77);
                    assertThat(suggestion.longitude()).isEqualTo(19.45);
                });
    }

    @Test
    void returnsServiceUnavailableWhenApiKeyIsMissing() {
        var service = new GeoapifyService(RestClient.builder(), "");

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.getSuggestions("Warszawa"))
                .satisfies(error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));
    }
}
