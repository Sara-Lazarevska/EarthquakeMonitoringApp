package app.earthquakemonitoringapp.service.domain.impl;

import app.earthquakemonitoringapp.dto.FeatureCollectionDto;
import app.earthquakemonitoringapp.dto.FeatureDto;
import app.earthquakemonitoringapp.model.Earthquake;
import app.earthquakemonitoringapp.service.domain.EarthquakeDomainService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class EarthquakeDomainServiceImpl implements EarthquakeDomainService {

    @Override
    public List<Earthquake> filterAndMap(FeatureCollectionDto response) {
        return response.getFeatures().stream()
                .filter(Objects::nonNull)
                .filter(this::isValidFeature)
                .map(this::mapToEntity)
                .collect(Collectors.toMap(
                        Earthquake::getUsgsId,
                        eq -> eq,
                        (first, duplicate) -> first
                ))
                .values()
                .stream()
                .toList();
    }
    private boolean isValidFeature(FeatureDto feature) {
        return feature.getId() != null
                && feature.getProperties() != null
                && feature.getProperties().getMag() != null;
    }

    private Earthquake mapToEntity(FeatureDto feature) {
        var props = feature.getProperties();
        var geometry = feature.getGeometry();

        Double lon = null;
        Double lat = null;
        Double depth = null;

        if (geometry != null
                && geometry.getCoordinates() != null
                && geometry.getCoordinates().size() == 3) {

            lon = geometry.getCoordinates().get(0);
            lat = geometry.getCoordinates().get(1);
            depth = geometry.getCoordinates().get(2);
        }

        return Earthquake.builder()
                .usgsId(feature.getId())
                .magnitude(props.getMag())
                .magType(props.getMagType())
                .place(props.getPlace())
                .title(props.getTitle())
                .eventTime(props.getTime())
                .longitude(lon)
                .latitude(lat)
                .depth(depth)
                .build();
    }
}