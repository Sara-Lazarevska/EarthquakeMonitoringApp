package app.earthquakemonitoringapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EarthquakeResponseDto {
    private Long id;
    private String usgsId;
    private Double magnitude;
    private String magType;
    private String place;
    private String title;
    private Long eventTime;
    private Double longitude;
    private Double latitude;
    private Double depth;
}