package com.notzed.cachingweather.controller;

import com.notzed.cachingweather.entity.WeatherResponse;
import com.notzed.cachingweather.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/weather")
@RequiredArgsConstructor
public class WeatherController {


    private final WeatherService weatherService;

    @GetMapping("/temperature")
    public String getTemperature(@RequestParam String city){
        Double temp = weatherService.getTemperature(city);
        return temp != null ?
                String.format("Current temperature in %s is %.2f°C",
                city, temp) : "Temperature data is not available for: " + city ;
    }

    @GetMapping("/temperature/bulk")
    public Map<String, Double> getMultiple(@RequestParam List<String> cities){
        return cities.stream()
                .collect(Collectors.toMap(
                        city -> city,
                        weatherService::getTemperature,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<WeatherResponse> refresh(@RequestParam String city){
        return ResponseEntity.ok(weatherService.refreshWeather(city));
    }

    @DeleteMapping("/cache")
    public ResponseEntity<Void> clearCache(@RequestParam(required = false) String city){
        if(city != null) {
            weatherService.evictCity(city);
        } else {
            weatherService.clearAll();
        }
        return ResponseEntity.noContent().build();
    }
}
