package app.earthquakemonitoringapp.web;

import app.earthquakemonitoringapp.model.Earthquake;
import app.earthquakemonitoringapp.service.application.EarthquakeApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/earthquakes")
@RequiredArgsConstructor
public class EarthquakeController {

    private final EarthquakeApplicationService earthquakeApplicationService;

    @GetMapping("/refresh")
    public List<Earthquake> refresh() {
        return earthquakeApplicationService.refreshEarthquakeData();
    }

    @GetMapping
    public List<Earthquake> getLastHour() {
        return earthquakeApplicationService.getEarthquakesLastHour();
    }

    @GetMapping("/filter")
    public List<Earthquake> filterByMagnitude() {
        return earthquakeApplicationService.filterByMagnitude();
    }

    @GetMapping("/after")
    public List<Earthquake> getAfterTime(@RequestParam Long time) {
        return earthquakeApplicationService.getAfterTime(time);
    }

    @DeleteMapping("/{usgsId}")
    public void delete(@PathVariable String usgsId) {
        earthquakeApplicationService.deleteByUsgsId(usgsId);
    }
}
