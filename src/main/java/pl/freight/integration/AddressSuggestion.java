package pl.freight.integration;

public record AddressSuggestion(
        String formattedAddress,
        String city,
        String street,
        String houseNumber,
        String postalCode,
        String countryCode,
        Double latitude,
        Double longitude
) {
}
