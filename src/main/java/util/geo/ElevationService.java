package util.geo;

import java.io.IOException;
import java.util.List;

public interface ElevationService
{
    /**
     * Retrieves elevations for a list of geographic coordinates.
     *
     * @param coordinates the coordinates for which to retrieve elevations
     * @return elevations in meters, in the same order as the supplied coordinates
     * @throws IOException if network or response errors
     * @throws InterruptedException allows callers to handle interrupted HTTP requests properly
     */
    List<Double> getElevations(List<GeoCoordinates> coordinates) throws IOException, InterruptedException;
}
