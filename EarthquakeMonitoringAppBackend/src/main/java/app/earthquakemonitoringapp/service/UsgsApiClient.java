package app.earthquakemonitoringapp.service;


import app.earthquakemonitoringapp.dto.FeatureCollectionDto;
import app.earthquakemonitoringapp.exception.ExternalApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class UsgsApiClient implements UsgsClientPort {

    private final RestTemplate restTemplate;

    @Value("${usgs.api.url}")
    private String usgsApiUrl;

    @Override
    public FeatureCollectionDto fetchLatestEarthquakes() {
        try {
            FeatureCollectionDto response = restTemplate.getForObject(usgsApiUrl, FeatureCollectionDto.class);

            if (response == null || response.getFeatures() == null) {
                throw new ExternalApiException("USGS API returned empty or invalid response");
            }

            return response;

        } catch (RestClientException e) {
            throw new ExternalApiException("Failed to fetch data from USGS API: " + e.getMessage(), e);
        }
    }
}