package app.earthquakemonitoringapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PropertiesDto {
    private Double mag;
    private String magType;
    private String place;
    private String title;
    private Long time;
}