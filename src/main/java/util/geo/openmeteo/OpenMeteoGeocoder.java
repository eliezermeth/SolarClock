package util.geo.openmeteo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import util.geo.GeoCodingResult;
import util.geo.GeoCodingService;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Geocoding service using the Open-Meteo Geocoding API
 */
public class OpenMeteoGeocoder implements GeoCodingService
{
    private static final String API_URL = "https://geocoding-api.open-meteo.com/v1/search";

    private static final int DEFAULT_RESULT_COUNT = 10;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenMeteoGeocoder()
    {
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<GeoCodingResult> search(String name) throws IOException, InterruptedException
    {
        if (name == null || name.isBlank())
            return List.of(); // no results

        String searchName = name.trim();

        // Open-Meteo requires at least two characters
        if (searchName.length() < 2)
            return List.of();

        String encodedName = URLEncoder.encode(searchName, StandardCharsets.UTF_8);
        String url = API_URL
                + "?name=" + encodedName
                + "&count=" + DEFAULT_RESULT_COUNT
                + "&language=en"
                + "&format=json";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) // request failed
            throw new IOException("Open-Meteo request failed.  HTTP status: " + response.statusCode());

        SearchResponse searchResponse = objectMapper.readValue(response.body(), SearchResponse.class);
        if (searchResponse.results == null)
            return List.of();

        return searchResponse.results;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SearchResponse(List<GeoCodingResult> results) {}
}
