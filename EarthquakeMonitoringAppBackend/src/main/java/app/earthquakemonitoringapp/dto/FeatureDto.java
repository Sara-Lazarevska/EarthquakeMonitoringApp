package app.earthquakemonitoringapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeatureDto {
    private String id; // usgsId
    private PropertiesDto properties;
    private GeometryDto geometry;
}
