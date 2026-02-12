package com.backend.weather.service;

import com.backend.weather.entity.WeatherInfo;
import com.backend.weather.repository.WeatherRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@Service
public class WeatherService {

    private final WeatherRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();

    private final String API_KEY = "9625baf2deb52a8f2b8cf1fb937bffd5";

    public WeatherService(WeatherRepository repository) {
        this.repository = repository;
    }

    public WeatherInfo getWeather(String pincode, LocalDate date) {

        // Check if data already exists in DB
        Optional<WeatherInfo> existing =
                repository.findByPincodeAndDate(pincode, date);

        if (existing.isPresent()) {
            System.out.println("Returning data from DB...");
            return existing.get();
        }

        System.out.println("Calling external API...");

        //Convert Pincode to Latitude & Longitude
        String geoUrl =
                "http://api.openweathermap.org/geo/1.0/zip?zip="
                        + pincode + ",IN&appid=" + API_KEY;

        Map geoResponse = restTemplate.getForObject(geoUrl, Map.class);

        Double lat = (Double) geoResponse.get("lat");
        Double lon = (Double) geoResponse.get("lon");

        // Get Weather using lat/lon
        String weatherUrl =
                "https://api.openweathermap.org/data/2.5/weather?lat="
                        + lat + "&lon=" + lon + "&units=metric&appid=" + API_KEY;

        Map weatherResponse =
                restTemplate.getForObject(weatherUrl, Map.class);

        Map main = (Map) weatherResponse.get("main");

        WeatherInfo weather = new WeatherInfo();
        weather.setPincode(pincode);
        weather.setLatitude(lat);
        weather.setLongitude(lon);
        weather.setDate(date);
        weather.setTemperature((Double) main.get("temp"));
        weather.setHumidity((Integer) main.get("humidity"));
        weather.setDescription("Weather fetched from API");

        return repository.save(weather);
    }
}
