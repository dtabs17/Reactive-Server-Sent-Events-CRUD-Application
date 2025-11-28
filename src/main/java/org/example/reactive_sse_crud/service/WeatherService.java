package org.example.reactive_sse_crud.service;

import org.example.reactive_sse_crud.dto.WeatherDto;
import org.example.reactive_sse_crud.repository.WeatherRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class WeatherService {

    private final WebClient webClient;
    private final WeatherRepository weatherRepository;

    public WeatherService(WebClient webClient, WeatherRepository weatherRepository) {
        this.webClient = webClient;
        this.weatherRepository = weatherRepository;
    }


    public Flux<WeatherDto> streamWeatherDataContinuously() {
        return Flux.interval(Duration.ofSeconds(2)) // every 2 seconds
                .flatMap(i -> webClient.get()
                        .retrieve()
                        .bodyToMono(WeatherDto.class)
                        .map(this::transformData)
                        .onErrorResume(e -> {
                            WeatherDto errorDto = new WeatherDto();
                            errorDto.setCondition("Error: " + e.getMessage());
                            return Mono.just(errorDto);
                        })
                );
    }

    public Flux<WeatherDto> streamAndSaveSignificantDataContinuously(Double minTemp, Double maxWind) {
        return streamWeatherDataContinuously()
                .flatMap(weather -> {
                    boolean valid = weather.getTemperature() != null && weather.getWindspeed() != null;
                    boolean noCriteria = (minTemp == null && maxWind == null);

                    if (!valid || noCriteria) {
                        return Mono.just(weather);
                    }

                    boolean isSignificant =
                            (minTemp == null || weather.getTemperature() > minTemp) &&
                                    (maxWind == null || weather.getWindspeed() < maxWind);

                    return isSignificant
                            ? weatherRepository.save(weather)
                            : Mono.just(weather);
                })
                .onErrorResume(e -> {
                    WeatherDto errorDto = new WeatherDto();
                    errorDto.setCondition("Error: " + e.getMessage());
                    return Mono.just(errorDto);
                });
    }


    private WeatherDto transformData(WeatherDto data) {
        if (data.getTemperature() != null) {
            double celsius = (data.getTemperature() - 32) * 5 / 9;
            data.setTemperature(Math.round(celsius * 10.0) / 10.0);
        }
        return data;
    }
}

