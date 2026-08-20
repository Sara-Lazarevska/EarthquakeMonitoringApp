package app.earthquakemonitoringapp.service.application.impl;

import app.earthquakemonitoringapp.dto.FeatureCollectionDto;
import app.earthquakemonitoringapp.model.Earthquake;
import app.earthquakemonitoringapp.repository.EarthquakeRepository;
import app.earthquakemonitoringapp.service.UsgsClientPort;
import app.earthquakemonitoringapp.service.application.EarthquakeApplicationService;
import app.earthquakemonitoringapp.service.domain.EarthquakeDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EarthquakeApplicationServiceImpl implements EarthquakeApplicationService {

    private static final double MIN_MAGNITUDE = 2.0;
    private static final long ONE_HOUR_MILLIS = 60 * 60 * 1000;

    private final UsgsClientPort usgsClientPort;
    private final EarthquakeDomainService earthquakeDomainService;
    private final EarthquakeRepository earthquakeRepository;

    @Override
    @Transactional
    public List<Earthquake> refreshEarthquakeData() {

        FeatureCollectionDto response = usgsClientPort.fetchLatestEarthquakes();

        List<Earthquake> earthquakes = earthquakeDomainService.filterAndMap(response);

        earthquakeRepository.deleteAll();
        earthquakeRepository.flush(); // осигурува DELETE да заврши пред INSERT

        List<Earthquake> saved = earthquakeRepository.saveAll(earthquakes);

        log.info("Refreshed earthquake data: {} records saved", saved.size());
        return saved;
    }

    @Override
    public List<Earthquake> getAll() {
        return earthquakeRepository.findAll();
    }

    @Override
    public List<Earthquake> getAfterTime(Long time) {
        return earthquakeRepository.findByEventTimeAfter(time);
    }

    @Override
    public List<Earthquake> getEarthquakesLastHour() {
        long oneHourAgo = System.currentTimeMillis() - ONE_HOUR_MILLIS;
        return earthquakeRepository.findByEventTimeAfter(oneHourAgo);
    }

    @Override
    public List<Earthquake> filterByMagnitude() {
        return earthquakeRepository.findAll().stream()
                .filter(eq -> eq.getMagnitude() != null)
                .filter(eq -> eq.getMagnitude() > MIN_MAGNITUDE)
                .toList();
    }

    @Override
    @Transactional
    public void deleteByUsgsId(String usgsId) {
        earthquakeRepository.deleteByUsgsId(usgsId);
    }
}