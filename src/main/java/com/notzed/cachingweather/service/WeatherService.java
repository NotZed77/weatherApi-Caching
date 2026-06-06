package com.notzed.cachingweather.service;

import com.notzed.cachingweather.entity.WeatherResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final RestTemplate restTemplate;

    @Value("${openweather.api.key}")
    private String apiKey;

    @Value("${openweather.api.url}")
    private String apiUrl;

    @Cacheable(cacheNames = "weather", key = "#city.toLowerCase()")
        public Double getTemperature(String city) {
        log.info("Cache MISS - fetching from API for: {}", city);
        WeatherResponse response = fetchFromApi(city);
        return response != null ? response.getMain().getTemp() : null;
    }

    @CacheEvict(cacheNames = "weather", key = "#city.toLowerCase()")
    public void evictCity(String city) {}

    @CacheEvict(value = "weather", allEntries = true)
    public void clearAll(){}

    public WeatherResponse refreshWeather(String city){
        clearAll();
        return fetchFromApi(city);
    }


    private WeatherResponse fetchFromApi(String city) {
        String url = String.format("%s/weather?q=%s&appid=%s&units=metric",
                apiUrl, city, apiKey);

        return restTemplate.getForObject(url, WeatherResponse.class);
    }

}
