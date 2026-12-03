package util.geo.openmeteo;

import org.junit.jupiter.api.Test;
import util.geo.GeoCodingResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenMeteoGeocoderTest
{
    private final OpenMeteoGeocoder geocoder = new OpenMeteoGeocoder();

    @Test
    void searchesForJerusalem() throws Exception
    {
        List<GeoCodingResult> results = geocoder.search("Jerusalem");

        assertFalse(results.isEmpty());

        results.forEach(System.out::println);

        assertTrue(results.stream().anyMatch(
                result -> result.name().equalsIgnoreCase("Jerusalem")));
    }

    @Test
    void returnsEmptyListForBlankSearch() throws Exception
    {
        assertTrue(geocoder.search("").isEmpty());
        assertTrue(geocoder.search("   ").isEmpty());
        assertTrue(geocoder.search(null).isEmpty());
    }

    @Test
    void returnsMultipleResultsWhenAvailable() throws Exception
    {
        List<GeoCodingResult> results = geocoder.search("Springfield");

        assertFalse(results.isEmpty());

        results.forEach(System.out::println);
    }
}