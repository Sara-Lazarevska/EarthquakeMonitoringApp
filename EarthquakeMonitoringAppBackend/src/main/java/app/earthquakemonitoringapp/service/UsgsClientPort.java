package app.earthquakemonitoringapp.service;

import app.earthquakemonitoringapp.dto.FeatureCollectionDto;

public interface UsgsClientPort {

    FeatureCollectionDto fetchLatestEarthquakes();
}