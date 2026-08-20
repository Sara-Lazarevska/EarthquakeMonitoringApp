package app.earthquakemonitoringapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "earthquake")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Earthquake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usgs_id", unique = true, nullable = false)
    private String usgsId;

    private Double magnitude;
    private String magType;
    private String place;
    private String title;

    @Column(name = "event_time", nullable = false)
    private Long eventTime;

    private Double longitude;
    private Double latitude;
    private Double depth;
}