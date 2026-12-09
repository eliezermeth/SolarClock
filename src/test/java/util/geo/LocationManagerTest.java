package util.geo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LocationManagerTest
{
    private Path testFile;
    private LocationManager manager;

    private static final GeoData NEW_YORK = new GeoData(
            "New York", 40.7143, -74.006, 51.0, false, "America/New_York");
    private static final GeoData JERUSALEM = new GeoData(
            "Jerusalem, Israel", 31.7683, 35.2137, 754.0, true, "Asia/Jerusalem");

    @BeforeEach
    void setUp() throws IOException
    {
        testFile = Files.createTempFile("location-manager-test", ".yaml");

        Files.deleteIfExists(testFile);

        manager = new LocationManager(testFile, false);
    }

    @AfterEach
    void tearDown() throws IOException
    {
        Files.deleteIfExists(testFile);
    }

    @Test
    void constructorWithMissingFile()
    {
        assertEquals(0, manager.size());
        assertTrue(manager.getLocations().isEmpty());
    }

    @Test
    void addLocation()
    {
        manager.addLocation(NEW_YORK);

        assertEquals(1, manager.size());
        assertTrue(manager.containsLocation("New York"));

        GeoData result = manager.getLocation("New York");

        assertNotNull(result);
        assertEquals("New York", result.getName());
        assertEquals(NEW_YORK.getLatitude(), result.getLatitude());
        assertEquals(NEW_YORK.getLongitude(), result.getLongitude());
        assertEquals(NEW_YORK.getElevation(), result.getElevation());
        assertEquals(NEW_YORK.isElevationLocked(),result.isElevationLocked());
        assertEquals(NEW_YORK.getTimezone(), result.getTimezone());
    }

    @Test
    void addLocationReplacesExistingLocation()
    {
        manager.addLocation(NEW_YORK);

        GeoData replacement = new GeoData(
                "New York", 50.0, -85.0, 500.0, true, "America/New_York");

        manager.addLocation(replacement);

        assertEquals(1, manager.size());

        GeoData result = manager.getLocation("New York");

        assertNotNull(result);
        assertEquals(50.0, result.getLatitude());
        assertEquals(-85.0, result.getLongitude());
        assertEquals(500.0, result.getElevation());
        assertTrue(result.isElevationLocked());
    }

    @Test
    void addNullLocation()
    {
        assertThrows(IllegalArgumentException.class, () -> manager.addLocation(null));
    }

    @Test
    void addLocationWithBlankName()
    {
        GeoData location = new GeoData(
                "", 1.0, 2.0, null, false, "UTC");

        assertThrows(IllegalArgumentException.class, () -> manager.addLocation(location));
    }

    @Test
    void removeLocation()
    {
        manager.addLocation(NEW_YORK);

        assertTrue(manager.containsLocation("New York"));

        boolean removed = manager.removeLocation("New York");

        assertTrue(removed);
        assertFalse(manager.containsLocation("New York"));
        assertEquals(0, manager.size());
    }

    @Test
    void removeMissingLocation()
    {
        assertFalse(manager.removeLocation("Does Not Exist"));
    }

    @Test
    void containsLocation()
    {
        manager.addLocation(NEW_YORK);

        assertTrue(manager.containsLocation("New York"));
        assertFalse(manager.containsLocation("Jerusalem"));
    }

    @Test
    void getLocations()
    {
        manager.addLocation(NEW_YORK);
        manager.addLocation(JERUSALEM);

        List<GeoData> locations = manager.getLocations();

        assertEquals(2, locations.size());
        assertTrue(locations.contains(NEW_YORK));
        assertTrue(locations.contains(JERUSALEM));
    }

    @Test
    void getLocationsReturnsCopy()
    {
        manager.addLocation(NEW_YORK);

        List<GeoData> locations = manager.getLocations();

        locations.clear();

        assertEquals(1, manager.size());
        assertTrue(manager.containsLocation("New York"));
    }

    @Test
    void getLocationExactMatch()
    {
        manager.addLocation(NEW_YORK);
        manager.addLocation(JERUSALEM);

        GeoData result = manager.getLocation("New York");

        assertSame(NEW_YORK, result);
    }

    @Test
    void getLocationPartialName()
    {
        manager.addLocation(NEW_YORK);
        manager.addLocation(JERUSALEM);

        GeoData result = manager.getLocation("Jerusalem");

        assertSame(JERUSALEM, result);
    }

    @Test
    void getLocationCaseInsensitive()
    {
        manager.addLocation(NEW_YORK);

        GeoData result = manager.getLocation("New York");

        assertSame(NEW_YORK, result);
    }

    @Test
    void getLocationContainedName()
    {
        manager.addLocation(NEW_YORK);
        manager.addLocation(JERUSALEM);

        GeoData result = manager.getLocation("Israel");

        assertSame(JERUSALEM, result);
    }

    @Test
    void getLocationFuzzyMatch()
    {
        manager.addLocation(NEW_YORK);
        manager.addLocation(JERUSALEM);

        GeoData result = manager.getLocation("Jerusalem, Isreal");

        assertSame(JERUSALEM, result);
    }

    @Test
    void getLocationReturnsNullWhenEmpty()
    {
        assertNull(manager.getLocation("New York"));
    }

    @Test
    void getLocationNullName()
    {
        manager.addLocation(NEW_YORK);

        assertNull(manager.getLocation(null));
    }

    @Test
    void getLocationBlankName()
    {
        manager.addLocation(NEW_YORK);

        assertNull(manager.getLocation(""));
        assertNull(manager.getLocation("   "));
    }

    @Test
    void saveAndLoad() throws IOException
    {
        manager.addLocation(NEW_YORK);
        manager.addLocation(JERUSALEM);

        manager.save();

        LocationManager loadedManager = new LocationManager(testFile);

        assertEquals(2, loadedManager.size());

        GeoData newYork = loadedManager.getLocation("New York");
        GeoData jerusalem = loadedManager.getLocation("Jerusalem, Israel");

        assertNotNull(newYork);
        assertNotNull(jerusalem);

        assertGeoDataEquals(NEW_YORK, newYork);
        assertGeoDataEquals(JERUSALEM, jerusalem);
    }

    @Test
    void saveCreatesParentDirectories() throws IOException
    {
        Path nestedDirectory = testFile.getParent().resolve("location-manager-test");

        Path nestedFile = nestedDirectory.resolve("locations.yaml");

        try
        {
            LocationManager nestedManager = new LocationManager(nestedFile, false);

            nestedManager.addLocation(NEW_YORK);
            nestedManager.save();

            assertTrue(Files.exists(nestedFile));
        }
        finally
        {
            Files.deleteIfExists(nestedFile);
            Files.deleteIfExists(nestedDirectory);
        }
    }

    @Test
    void nullElevationIsPreserved() throws IOException
    {
        GeoData location = new GeoData(
                "Unknown Elevation", 1.0, 1.0, null, false, "America/New_York");

        manager.addLocation(location);
        manager.save();

        LocationManager loadedManager = new LocationManager(testFile);

        GeoData loaded = loadedManager.getLocation("Unknown Elevation");

        assertNotNull(loaded);
        assertNull(loaded.getElevation());
        assertFalse(loaded.isElevationLocked());
    }

    @Test
    void elevationLockedIsPreserved() throws IOException
    {
        manager.addLocation(JERUSALEM);
        manager.save();

        LocationManager loadedManager = new LocationManager(testFile);

        GeoData loaded = loadedManager.getLocation("Jerusalem, Israel");

        assertNotNull(loaded);
        assertEquals(754.0, loaded.getElevation());
        assertTrue(loaded.isElevationLocked());
    }

    @Test
    void saveEmptyManager() throws IOException
    {
        manager.save();

        assertTrue(Files.exists(testFile));

        LocationManager loadedManager = new LocationManager(testFile);

        assertEquals(0, loadedManager.size());
    }

    @Test
    void levenshteinDistance()
    {
        assertEquals( 0, LocationManager.levenshteinDistance("New York", "New York"));
        assertEquals(1,LocationManager.levenshteinDistance("New York", "New Yor"));
        assertEquals(3,LocationManager.levenshteinDistance("kitten", "sitting"));
    }

    @Test
    void findMostSimilar()
    {
        String[] locations = {
                "New York",
                "Pikesville, MD",
                "Jerusalem, Israel",
                "Sydney, Australia"
        };

        assertEquals("New York", LocationManager.findMostSimilar("New Yor", locations));
        assertEquals("Jerusalem, Israel", LocationManager.findMostSimilar("Jerusalem, Isreal", locations));
    }

    @Test
    void createsFileFromExampleWhenMissing() throws IOException
    {
        LocationManager initializedManager = new LocationManager(testFile, true);

        assertTrue(Files.exists(testFile));
        assertTrue(initializedManager.size() > 0);

        assertNotNull(initializedManager.getLocation("Jerusalem, Israel"));
    }

    @Test
    void existingFileIsNotOverwritten() throws IOException
    {
        String originalContent = """
                locations:
                  - name: Test Location
                    latitude: 10.0
                    longitude: 20.0
                    elevation: null
                    elevationLocked: false
                    timezone: UTC
                """;

        Files.writeString(testFile, originalContent);

        LocationManager initializedManager = new LocationManager(testFile, true);

        assertNotNull(originalContent, Files.readString(testFile));

        assertEquals(1, initializedManager.size());
        assertNotNull(initializedManager.getLocation("Test Location"));
    }

    @Test
    void createsParentDirectoriesWhenInitializing() throws IOException
    {
        Path nestedDirectory = testFile.getParent().resolve("initialization-test");

        Path nestedFile = nestedDirectory.resolve("locations.yaml");

        try {
            LocationManager initializedManager =new LocationManager(nestedFile, true);

            assertTrue(Files.isDirectory(nestedDirectory));
            assertTrue(Files.exists(nestedFile));
            assertTrue(initializedManager.size() > 0);
        } finally {
            Files.deleteIfExists(nestedFile);
            Files.deleteIfExists(nestedDirectory);
        }
    }

    @Test
    void throwsExceptionWhenExampleResourceIsMissing()
    {
        assertThrows(IOException.class, () -> LocationManager.copyExampleFile(testFile, null));
        assertFalse(Files.exists(testFile));
    }

    @Test
    void updateElevationSingleLocation() throws IOException, InterruptedException
    {
        GeoData location = new GeoData(
                "Test Location", 40.0, -74.0, null, false, "America/New_York");

        double updatedElevation = 321.0;

        Double result = manager.updateElevation(location, coordinates ->
        {
            assertEquals(1, coordinates.size());
            assertEquals(40.0, coordinates.get(0).latitude());
            assertEquals( -74.0, coordinates.get(0).longitude());

            return List.of(updatedElevation);
        });

        assertEquals(updatedElevation, result);
        assertEquals(updatedElevation, location.getElevation());
    }

    @Test
    void updateElevationSingleLockedLocation() throws IOException, InterruptedException
    {
        GeoData location = new GeoData(
                "Locked Location",
                40.0,
                -74.0,
                51.0,
                true,
                "America/New_York"
        );

        Double result = manager.updateElevation(location, coordinates ->
        {
            fail("Elevation service should not be called.");
            return List.of();
        });

        assertEquals(51.0, result);
        assertEquals(51.0, location.getElevation());
    }

    @Test
    void updateElevationListPreservesOrderAndSkipsLockedLocations() throws IOException, InterruptedException
    {
        GeoData first = new GeoData(
                "First", 40.0, -74.0, null, false, "America/New_York");
        GeoData locked = new GeoData(
                "Locked", 31.0, 35.0, 754.0, true, "Asia/Jerusalem");
        GeoData third = new GeoData(
                "Third", 41.0, -75.0, 200.0, false, "America/New_York");

        List<Double> results = manager.updateElevation(List.of(first, locked, third), coordinates ->
        {
            assertEquals(2, coordinates.size());
            assertEquals(40.0, coordinates.get(0).latitude());
            assertEquals(-74.0, coordinates.get(0).longitude());
            assertEquals(41.0, coordinates.get(1).latitude());
            assertEquals(-75.0, coordinates.get(1).longitude());

            return List.of(321.0, 456.0);
        });

        assertEquals(List.of(321.0, 754.0, 456.0), results);
        assertEquals(321.0, first.getElevation());
        assertEquals(754.0, locked.getElevation());
        assertEquals(456.0, third.getElevation());
    }

    @Test
    void updateElevationFailureDoesNotModifyLocatons()
    {
        GeoData first = new GeoData(
                "First", 30.0, -60.0, 100.0, false, "America/New_York");
        GeoData second = new GeoData(
                "Second", 40.0, -75.0, 200.0, false, "America/New_York");

        assertThrows(IOException.class, () ->
                manager.updateElevation(List.of(first, second), coordinates ->
                {
                    throw new IOException("Service unavailable.");
                }));
        assertEquals(100.0, first.getElevation());
        assertEquals(200.0, second.getElevation());
    }

    @Test
    void updateElevationRejectsNullLocation()
    {
        assertThrows(IllegalArgumentException.class,
                () -> manager.updateElevation((GeoData) null, coordinates -> List.of()));
    }

    @Test
    void updateElevationRejectsNullLocationList()
    {
        assertThrows(IllegalArgumentException.class,
                () -> manager.updateElevation((List<GeoData>) null, coordinates -> List.of()));
    }

    @Test
    void updateElevationRejectsNullService()
    {
        GeoData location = new GeoData(
                "Test", 40.0, -74.0, null, false, "America/New_York"
        );

        assertThrows(IllegalArgumentException.class, () -> manager.updateElevation(location, null));
    }

    @Test
    void updateElevationRejectsNullEntryInList()
    {
        GeoData location = new GeoData(
                "Test", 40.0, -74.0, null, false, "America/New_York");

        List<GeoData> locations = new ArrayList<>();
        locations.add(location);
        locations.add(null);

        assertThrows(IllegalArgumentException.class,
                () -> manager.updateElevation(locations, coordinates -> List.of(321.0)));
    }

    @Test
    void updateElevationRejectsNullServiceResponse()
    {
        GeoData location = new GeoData(
                "Test", 40.0, -74.0, 100.0, false, "America/New_York");

        assertThrows(IOException.class, () -> manager.updateElevation(location, coordinates -> null));
        assertEquals(100.0, location.getElevation());
    }

    @Test
    void updateElevationRejectsIncorrectResultCount()
    {
        GeoData first = new GeoData(
                "First", 40.0, -74.0, 100.0, false, "America/New_York");
        GeoData second = new GeoData(
                "Second", 41.0, -75.0, 200.0, false, "America/New_York");

        assertThrows(IOException.class,
                () -> manager.updateElevation(List.of(first, second), coordinates -> List.of(321.0)));
        assertEquals(100.0, first.getElevation());
        assertEquals(200.0, second.getElevation());
    }

    @Test
    void updateElevationRejectsInvalidElevation()
    {
        GeoData location = new GeoData(
                "Test", 40.0, -74.0, 100.0, false, "America/New_York");

        assertThrows(IOException.class,
                () -> manager.updateElevation(location, coordinates -> List.of(Double.NaN)));
        assertEquals(100.0, location.getElevation());
    }

    /**
     * Compares all fields of two NewGeoData objects.
     */
    private void assertGeoDataEquals(GeoData expected, GeoData actual)
    {
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getLatitude(), actual.getLatitude());
        assertEquals(expected.getLongitude(), actual.getLongitude());
        assertEquals(expected.getElevation(), actual.getElevation());
        assertEquals(expected.isElevationLocked(), actual.isElevationLocked());
        assertEquals(expected.getTimezone(), actual.getTimezone());
    }
}
