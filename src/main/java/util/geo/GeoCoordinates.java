package util.geo;

public record GeoCoordinates(double latitude, double longitude)
{
    /**
     * Create a latitude/longitude coordinate on the globe.
     *
     * @param latitude latitude of coordinate
     * @param longitude longitude of coordinate
     * @throws IllegalArgumentException if either coordinate is invalid
     */
    public GeoCoordinates
    {
        if (coordOutsideRange(latitude, 90))
            throw new IllegalArgumentException("Invalid latitude: " + latitude);
        if (coordOutsideRange(longitude, 180))
            throw new IllegalArgumentException("Invalid longitude: " + longitude);
    }

    /**
     * Test if a coordinate is outside a valid range.
     *
     * @param coord the passed coordinate to test
     * @param range the positive and negative range the coord must fall within
     * @return if the coord is outside the valid range
     */
    private boolean coordOutsideRange(double coord, int range)
    {
        return (!Double.isFinite(coord) || coord < -range || coord > range);
    }
}
