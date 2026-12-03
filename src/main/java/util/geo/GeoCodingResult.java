package util.geo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a location returned by a geocoding service.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoCodingResult
(
        int id,
        String name,

        double latitude,
        double longitude,
        Double elevation,

        @JsonProperty("feature_code")
        String featureCode,

        @JsonProperty("country_code")
        String countryCode,

        String country,
        String timezone,
        List<String> postcodes,

        @JsonProperty("admin1")
        String admin1,

        @JsonProperty("admin2")
        String admin2,

        @JsonProperty("admin3")
        String admin3,

        @JsonProperty("admin4")
        String admin4


        )
{}
