package app.earthquakemonitoringapp.service.application;

import app.earthquakemonitoringapp.model.Earthquake;

import java.util.List;

public interface EarthquakeApplicationService {
    List<Earthquake> refreshEarthquakeData();

    List<Earthquake> getAll();

    List<Earthquake> getAfterTime(Long time);

    List<Earthquake> getEarthquakesLastHour();

    List<Earthquake> filterByMagnitude();

    void deleteByUsgsId(String usgsId);
}