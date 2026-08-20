package app.earthquakemonitoringapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeometryDto {
    private String type;
    private List<Double> coordinates;
}