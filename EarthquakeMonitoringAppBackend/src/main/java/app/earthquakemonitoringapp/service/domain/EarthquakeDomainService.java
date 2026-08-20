package app.earthquakemonitoringapp.service.domain;

import app.earthquakemonitoringapp.dto.FeatureCollectionDto;
import app.earthquakemonitoringapp.model.Earthquake;

import java.util.List;

public interface EarthquakeDomainService {
    List<Earthquake> filterAndMap(FeatureCollectionDto response);
}
