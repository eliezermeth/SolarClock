package util.geo.openmeteo;

import util.geo.GeoCoordinates;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentMatchers;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OpenMeteoElevationServiceTest
{
    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;

    private OpenMeteoElevationService service;

    @BeforeEach
    void setup()
    {
        service = new OpenMeteoElevationService(httpClient);
    }

    private void mockSuccessfulResponse(String json) throws Exception
    {
        when(httpClient.send(
                any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()
        )).thenReturn(httpResponse);

        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn(json);
    }

    @Test
    void unsuccessfulHttpResponseThrowsException() throws Exception
    {
        when(httpClient.send(
                any(HttpRequest.class),
                ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()
        )).thenReturn(httpResponse);

        when(httpResponse.statusCode()).thenReturn(500);

        IOException exception = assertThrows(
                IOException.class,
                () -> service.getElevations(List.of(new GeoCoordinates(31.7683, 35.2137)))
        );

        assertTrue(exception.getMessage().contains("500"));
        verify(httpResponse, never()).body();
    }

    @Test
    void missingElevationDataThrowsException() throws Exception
    {
        mockSuccessfulResponse("{}");

        IOException exception = assertThrows(
                IOException.class, () -> service.getElevations(List.of(new GeoCoordinates(0, 0)))
        );

        assertEquals("Open-Meteo returned no elevation data.", exception.getMessage());
    }

    @Test
    void unexpectedNumberOfElevationsThrowsException() throws Exception
    {
        List<GeoCoordinates> coordinates = List.of(
                new GeoCoordinates(0, 0), new GeoCoordinates(1, 1)
        );

        mockSuccessfulResponse("{\"elevation\":[100.0]}");

        IOException exception = assertThrows(IOException.class, () -> service.getElevations(coordinates));

        assertEquals("Open-Meteo returned an unexpected number of elevations.", exception.getMessage());
    }

    @Test
    void malformedJsonThrowsException() throws Exception
    {
        mockSuccessfulResponse("{invalid json}");

        assertThrows(IOException.class, () -> service.getElevations(
                List.of(new GeoCoordinates(10.0, 10.0))
        ));
    }

    @Test
    void emptyListReturnsEmptyList() throws Exception
    {
        assertTrue(service.getElevations(List.of()).isEmpty());
        verifyNoInteractions(httpClient);
    }

    @Test
    void nullListThrowsException()
    {
        assertThrows(IllegalArgumentException.class, () -> service.getElevations(null));
        verifyNoInteractions(httpClient);
    }

    @Test
    void nullCoordinateThrowsException()
    {
        List<GeoCoordinates> coordinates = new ArrayList<>();
        coordinates.add(null);
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> service.getElevations(coordinates));
        assertEquals("Coordinates cannot contain null elements.", exception.getMessage());
        verifyNoInteractions(httpClient);
    }

    @Test
    void nullCoordinateInValidListThrowsException()
    {
        List<GeoCoordinates> coordinates = Arrays.asList(
                new GeoCoordinates(40.7128, -74.0060),
                new GeoCoordinates(31.7683, 35.2137),
                null
        );
        assertThrows(IllegalArgumentException.class, () -> service.getElevations(coordinates));
        verifyNoInteractions(httpClient);
    }

    @Test
    void overOneHundredCoordinatesException()
    {
        List<GeoCoordinates> coordinates = new ArrayList<>();
        for (int i = 0; i < 101; i++)
            coordinates.add(new GeoCoordinates((double) i / 2, (double) i / 2));
        assertThrows(IllegalArgumentException.class, () -> service.getElevations(coordinates));
        verifyNoInteractions(httpClient);
    }

    @Test
    void singleCoordinateElevation() throws Exception
    {
        GeoCoordinates jerusalem = new GeoCoordinates(31.7683, 35.2137);
        mockSuccessfulResponse("{\"elevation\":[754.0]}");
        List<Double> elevations = service.getElevations(List.of(jerusalem));

        assertEquals(1, elevations.size());
        assertEquals(754.0, elevations.getFirst());
    }

    @Test
    void elevationsForMultipleCoordinates() throws Exception
    {
        List<GeoCoordinates> coordinates = List.of(
                new GeoCoordinates(40.7128, -74.0060),  // New York
                new GeoCoordinates(31.7683, 35.2137)    // Jerusalem
        );
        mockSuccessfulResponse("{\"elevation\":[10.0,754.0]}");
        List<Double> elevations = service.getElevations(coordinates);

        assertEquals(2, elevations.size());
        assertEquals(10.0, elevations.get(0));
        assertEquals(754.0, elevations.get(1));
    }
}