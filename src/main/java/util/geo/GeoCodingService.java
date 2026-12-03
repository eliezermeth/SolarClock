package util.geo;

import java.io.IOException;
import java.util.List;

/**
 * Defines a service for searching geographic locations by name.
 */
public interface GeoCodingService
{
    List<GeoCodingResult> search(String name) throws IOException, InterruptedException;
}
