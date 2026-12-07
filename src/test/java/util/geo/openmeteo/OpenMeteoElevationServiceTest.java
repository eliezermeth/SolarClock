package util.geo.openmeteo;

import org.junit.jupiter.api.Test;
import util.geo.GeoCoordinates;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenMeteoElevationServiceTest
{
    private final OpenMeteoElevationService service = new OpenMeteoElevationService();

    @Test
    void emptyListReturnsEmptyList() throws Exception
    {
        assertTrue(service.getElevations(List.of()).isEmpty());
    }

    @Test
    void nullListThrowsException()
    {
        assertThrows(IllegalArgumentException.class, () -> service.getElevations(null));
    }

    @Test
    void nullCoordinateThrowsException()
    {
        List<GeoCoordinates> coordinates = new ArrayList<>();
        coordinates.add(null);
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> service.getElevations(coordinates));
        assertEquals("Coordinates cannot contain null elements.", exception.getMessage());

        // embed null in otherwise valid list
        List<GeoCoordinates> coords1 = Arrays.asList(
                new GeoCoordinates(40.7128, -74.0060),
                new GeoCoordinates(31.7683, 35.2137)
        );
        assertDoesNotThrow(() -> service.getElevations(coords1));
        List<GeoCoordinates> coords2 = Arrays.asList(
                new GeoCoordinates(40.7128, -74.0060),
                new GeoCoordinates(31.7683, 35.2137),
                null
        );
        assertThrows(IllegalArgumentException.class, () -> service.getElevations(coords2));
    }

    @Test
    void overOneHundredCoordinatesException()
    {
        List<GeoCoordinates> coordinates = new ArrayList<>();
        for (int i = 0; i < 101; i++)
            coordinates.add(new GeoCoordinates((double) i / 2, (double) i / 2));
        assertThrows(IllegalArgumentException.class, () -> service.getElevations(coordinates));
    }

    @Test
    void singleCoordinateElevation() throws Exception
    {
        GeoCoordinates jerusalem = new GeoCoordinates(31.7683, 35.2137);
        List<Double> elevations = service.getElevations(List.of(jerusalem));

        assertEquals(1, elevations.size());
        assertNotNull(elevations.getFirst());
        assertTrue(Double.isFinite(elevations.getFirst()));
    }

    @Test
    void elevationsForMultipleCoordinates() throws Exception
    {
        List<GeoCoordinates> coordinates = List.of(
                new GeoCoordinates(40.7128, -74.0060),  // New York
                new GeoCoordinates(31.7683, 35.2137)    // Jerusalem
        );
        List<Double> elevations = service.getElevations(coordinates);

        assertEquals(2, elevations.size());
        assertTrue(Double.isFinite(elevations.get(0)));
        assertTrue(Double.isFinite(elevations.get(1)));
        // locations should have different elevations
        assertNotEquals(elevations.get(0), elevations.get(1));
    }
}