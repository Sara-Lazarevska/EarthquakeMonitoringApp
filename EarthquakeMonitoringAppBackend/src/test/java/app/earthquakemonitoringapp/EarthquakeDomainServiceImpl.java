package app.earthquakemonitoringapp;

import app.earthquakemonitoringapp.dto.FeatureCollectionDto;
import app.earthquakemonitoringapp.dto.FeatureDto;
import app.earthquakemonitoringapp.dto.GeometryDto;
import app.earthquakemonitoringapp.dto.PropertiesDto;
import app.earthquakemonitoringapp.model.Earthquake;
import app.earthquakemonitoringapp.service.domain.impl.EarthquakeDomainServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EarthquakeDomainServiceImplTest {

    private final EarthquakeDomainServiceImpl domainService = new EarthquakeDomainServiceImpl();

    @Test
    @DisplayName("Should correctly map valid feature to Earthquake entity")
    void shouldMapValidFeatureToEntity() {
        // given
        FeatureCollectionDto response = buildResponse(
                buildFeature("us1000abc", 4.5, "mb", "10km N of Skopje", "M 4.5 - 10km N of Skopje",
                        1755600000000L, 21.4, 42.0, 10.0)
        );

        // when
        List<Earthquake> result = domainService.filterAndMap(response);

        // then
        assertThat(result).hasSize(1);
        Earthquake eq = result.get(0);
        assertThat(eq.getUsgsId()).isEqualTo("us1000abc");
        assertThat(eq.getMagnitude()).isEqualTo(4.5);
        assertThat(eq.getMagType()).isEqualTo("mb");
        assertThat(eq.getPlace()).isEqualTo("10km N of Skopje");
        assertThat(eq.getLongitude()).isEqualTo(21.4);
        assertThat(eq.getLatitude()).isEqualTo(42.0);
        assertThat(eq.getDepth()).isEqualTo(10.0);
    }

    @Test
    @DisplayName("Should skip feature with null magnitude")
    void shouldSkipFeatureWithNullMagnitude() {
        // given
        FeatureDto invalidFeature = buildFeature("us123", null, "mb", "place", "title",
                1755600000000L, 21.0, 42.0, 5.0);
        FeatureCollectionDto response = buildResponse(invalidFeature);

        // when
        List<Earthquake> result = domainService.filterAndMap(response);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should skip feature with null id")
    void shouldSkipFeatureWithNullId() {
        // given
        FeatureDto invalidFeature = buildFeature(null, 3.0, "mb", "place", "title",
                1755600000000L, 21.0, 42.0, 5.0);
        FeatureCollectionDto response = buildResponse(invalidFeature);

        // when
        List<Earthquake> result = domainService.filterAndMap(response);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should handle missing geometry gracefully (null coordinates)")
    void shouldHandleMissingGeometry() {
        // given
        FeatureDto feature = buildFeature("us456", 3.0, "mb", "place", "title",
                1755600000000L, null, null, null);
        feature.setGeometry(null); // нема geometry воопшто
        FeatureCollectionDto response = buildResponse(feature);

        // when
        List<Earthquake> result = domainService.filterAndMap(response);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLongitude()).isNull();
        assertThat(result.get(0).getLatitude()).isNull();
        assertThat(result.get(0).getDepth()).isNull();
    }

    @Test
    @DisplayName("Should deduplicate features with same usgsId, keeping first occurrence")
    void shouldDeduplicateByUsgsId() {
        // given
        FeatureDto first = buildFeature("us789", 3.0, "mb", "place1", "title1",
                1755600000000L, 21.0, 42.0, 5.0);
        FeatureDto duplicate = buildFeature("us789", 5.0, "mb", "place2", "title2",
                1755600001000L, 22.0, 43.0, 6.0);
        FeatureCollectionDto response = buildResponse(first, duplicate);

        // when
        List<Earthquake> result = domainService.filterAndMap(response);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPlace()).isEqualTo("place1"); // го задржа првиот
    }

    @Test
    @DisplayName("Should return empty list when features list is empty")
    void shouldReturnEmptyListWhenNoFeatures() {
        // given
        FeatureCollectionDto response = new FeatureCollectionDto();
        response.setFeatures(List.of());

        // when
        List<Earthquake> result = domainService.filterAndMap(response);

        // then
        assertThat(result).isEmpty();
    }

    // --- helper методи за градење на test DTO-а ---

    private FeatureCollectionDto buildResponse(FeatureDto... features) {
        FeatureCollectionDto dto = new FeatureCollectionDto();
        dto.setFeatures(List.of(features));
        return dto;
    }

    private FeatureDto buildFeature(String id, Double mag, String magType, String place,
                                    String title, Long time, Double lon, Double lat, Double depth) {
        PropertiesDto props = new PropertiesDto();
        props.setMag(mag);
        props.setMagType(magType);
        props.setPlace(place);
        props.setTitle(title);
        props.setTime(time);

        GeometryDto geometry = null;
        if (lon != null && lat != null && depth != null) {
            geometry = new GeometryDto();
            geometry.setCoordinates(List.of(lon, lat, depth));
        }

        FeatureDto feature = new FeatureDto();
        feature.setId(id);
        feature.setProperties(props);
        feature.setGeometry(geometry);
        return feature;
    }
}