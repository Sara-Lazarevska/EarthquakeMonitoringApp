package app.earthquakemonitoringapp;

import app.earthquakemonitoringapp.dto.FeatureCollectionDto;
import app.earthquakemonitoringapp.dto.FeatureDto;
import app.earthquakemonitoringapp.dto.GeometryDto;
import app.earthquakemonitoringapp.dto.PropertiesDto;
import app.earthquakemonitoringapp.model.Earthquake;
import app.earthquakemonitoringapp.repository.EarthquakeRepository;
import app.earthquakemonitoringapp.service.UsgsClientPort;
import app.earthquakemonitoringapp.service.application.impl.EarthquakeApplicationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class EarthquakeApplicationServiceImplTest {

    @Autowired
    private EarthquakeApplicationServiceImpl applicationService;

    @Autowired
    private EarthquakeRepository earthquakeRepository;

    @MockitoBean
    private UsgsClientPort usgsClientPort; // mock-иран, не прави вистински HTTP повик

    @BeforeEach
    void cleanDatabase() {
        earthquakeRepository.deleteAll();
    }

    @Test
    @DisplayName("Should fetch, map and save earthquakes from USGS response")
    void shouldRefreshEarthquakeData() {
        // given
        when(usgsClientPort.fetchLatestEarthquakes())
                .thenReturn(buildResponse(
                        buildFeature("us1", 4.0, "test place 1", 1755600000000L),
                        buildFeature("us2", 5.5, "test place 2", 1755600001000L)
                ));

        // when
        List<Earthquake> result = applicationService.refreshEarthquakeData();

        // then
        assertThat(result).hasSize(2);
        assertThat(earthquakeRepository.findAll()).hasSize(2);
    }

    @Test
    @DisplayName("Should delete old records before inserting new ones")
    void shouldDeleteOldRecordsBeforeRefresh() {
        // given: постои стар запис во база
        earthquakeRepository.save(Earthquake.builder()
                .usgsId("old-record")
                .magnitude(1.0)
                .eventTime(1000L)
                .build());

        when(usgsClientPort.fetchLatestEarthquakes())
                .thenReturn(buildResponse(buildFeature("new-record", 4.0, "new place", 2000L)));

        // when
        applicationService.refreshEarthquakeData();

        // then
        List<Earthquake> all = earthquakeRepository.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getUsgsId()).isEqualTo("new-record");
    }

    @Test
    @DisplayName("Should filter earthquakes with magnitude greater than 2.0")
    void shouldFilterByMagnitude() {
        // given
        earthquakeRepository.saveAll(List.of(
                Earthquake.builder().usgsId("low").magnitude(1.5).eventTime(1000L).build(),
                Earthquake.builder().usgsId("high").magnitude(3.5).eventTime(1000L).build()
        ));

        // when
        List<Earthquake> result = applicationService.filterByMagnitude();

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsgsId()).isEqualTo("high");
    }

    @Test
    @DisplayName("Should return earthquakes after a given time")
    void shouldFilterAfterTime() {
        // given
        long now = System.currentTimeMillis();
        earthquakeRepository.saveAll(List.of(
                Earthquake.builder().usgsId("old").magnitude(3.0).eventTime(now - 10000).build(),
                Earthquake.builder().usgsId("recent").magnitude(3.0).eventTime(now + 10000).build()
        ));

        // when
        List<Earthquake> result = applicationService.getAfterTime(now);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsgsId()).isEqualTo("recent");
    }

    @Test
    @DisplayName("Should delete a specific earthquake by usgsId")
    void shouldDeleteByUsgsId() {
        // given
        earthquakeRepository.save(Earthquake.builder()
                .usgsId("to-delete")
                .magnitude(3.0)
                .eventTime(1000L)
                .build());

        // when
        applicationService.deleteByUsgsId("to-delete");

        // then
        assertThat(earthquakeRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("Should not throw when deleting non-existent usgsId")
    void shouldNotThrowWhenDeletingNonExistentId() {
        // when / then — не треба да фрли exception
        applicationService.deleteByUsgsId("does-not-exist");
    }

    // --- helper методи ---

    private FeatureCollectionDto buildResponse(FeatureDto... features) {
        FeatureCollectionDto dto = new FeatureCollectionDto();
        dto.setFeatures(List.of(features));
        return dto;
    }

    private FeatureDto buildFeature(String id, Double mag, String place, Long time) {
        PropertiesDto props = new PropertiesDto();
        props.setMag(mag);
        props.setMagType("mb");
        props.setPlace(place);
        props.setTitle("M " + mag + " - " + place);
        props.setTime(time);

        GeometryDto geometry = new GeometryDto();
        geometry.setCoordinates(List.of(21.0, 42.0, 10.0));

        FeatureDto feature = new FeatureDto();
        feature.setId(id);
        feature.setProperties(props);
        feature.setGeometry(geometry);
        return feature;
    }
}