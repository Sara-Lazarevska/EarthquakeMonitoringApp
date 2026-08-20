package app.earthquakemonitoringapp.repository;

import app.earthquakemonitoringapp.model.Earthquake;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EarthquakeRepository extends JpaRepository<Earthquake, Long> {
    List<Earthquake> findByMagnitudeGreaterThanEqual(Double magnitude);

    List<Earthquake> findByEventTimeAfter(Long time);

    List<Earthquake> findByMagnitudeGreaterThanAndEventTimeAfter(Double magnitude, Long time);

    boolean existsByUsgsId(String usgsId);

    void deleteByUsgsId(String usgsId);
}
