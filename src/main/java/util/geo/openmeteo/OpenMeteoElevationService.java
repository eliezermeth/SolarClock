package util.geo.openmeteo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import util.geo.ElevationService;
import util.geo.GeoCoordinates;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class OpenMeteoElevationService implements ElevationService
{
    private final String API_URL = "https://api.open-meteo.com/v1/elevation";
    private static final int MAX_COORDINATES = 100;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenMeteoElevationService()
    {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
    }

    /**
     * Constructor accepts an existing {@link HttpClient}, allowing injecting a Mockito mock during testing.
     *
     * @param httpClient {@link HttpClient} for {@link OpenMeteoElevationService} to use
     */
    OpenMeteoElevationService(HttpClient httpClient)
    {
        this.httpClient = httpClient;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<Double> getElevations(List<GeoCoordinates> coordinates) throws IOException, InterruptedException
    {
        // failure routing
        if (coordinates == null)
            throw new IllegalArgumentException("Coordinates cannot be null.");
        if (coordinates.isEmpty())
            return List.of();
        if (coordinates.size() > MAX_COORDINATES)
            throw new IllegalArgumentException("Open-Meteo accepts a maximum of " + MAX_COORDINATES + " coordinates.");
        if (coordinates.stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Coordinates cannot contain null elements.");

        String latitude = coordinates.stream()
                .map(c -> Double.toString(c.latitude())).collect(Collectors.joining(","));
        String longitude = coordinates.stream()
                .map(c -> Double.toString(c.longitude())).collect(Collectors.joining(","));

        String url = API_URL
                + "?latitude=" + URLEncoder.encode(latitude, StandardCharsets.UTF_8)
                + "&longitude=" + URLEncoder.encode(longitude, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200)
            throw new IOException("Open-Meteo elevation request failed.  HTTP status: " + response.statusCode());

        ElevationResponse elevationResponse = objectMapper.readValue(response.body(), ElevationResponse.class);
        // failure handling
        if (elevationResponse.elevation == null)
            throw new IOException("Open-Meteo returned no elevation data.");
        if (elevationResponse.elevation.size() != coordinates.size())
            throw new IOException("Open-Meteo returned an unexpected number of elevations.");

        return elevationResponse.elevation;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ElevationResponse(List<Double> elevation) {}
}
