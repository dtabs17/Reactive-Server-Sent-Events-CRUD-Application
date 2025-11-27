package org.example.reactive_sse_crud.controller;

import org.example.reactive_sse_crud.dto.WeatherDto;
import org.example.reactive_sse_crud.repository.WeatherRepository;
import org.example.reactive_sse_crud.service.WeatherService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin(origins = "*")
public class WeatherController {

    private final WeatherService weatherService;
    private final WeatherRepository weatherRepository;

    public WeatherController(WeatherService weatherService, WeatherRepository weatherRepository) {
        this.weatherService = weatherService;
        this.weatherRepository = weatherRepository;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<WeatherDto> streamWeather(@RequestParam(required = false) Double minTemp,
                                          @RequestParam(required = false) Double maxWind) {
        return weatherService.streamAndSaveSignificantDataContinuously(minTemp, maxWind);
    }

    @GetMapping
    public Flux<WeatherDto> getAllWeather() {
        return weatherRepository.findAll();
    }

    @GetMapping("/{id}")
    public Mono<WeatherDto> getWeatherById(@PathVariable String id) {
        return weatherRepository.findById(id);
    }

    @PostMapping
    public Mono<WeatherDto> createWeather(@RequestBody WeatherDto dto) {
        return weatherRepository.save(dto);
    }

    @PutMapping("/{id}")
    public Mono<WeatherDto> updateWeather(@PathVariable String id, @RequestBody WeatherDto updated) {
        return weatherRepository.findById(id)
                .flatMap(existing -> {
                    existing.setTemperature(updated.getTemperature());
                    existing.setWindspeed(updated.getWindspeed());
                    existing.setHumidity(updated.getHumidity());
                    existing.setCondition(updated.getCondition());
                    existing.setCity(updated.getCity());
                    existing.setTimestamp(updated.getTimestamp());
                    return weatherRepository.save(existing);
                });
    }


    @DeleteMapping("/{id}")
    public Mono<Void> deleteWeather(@PathVariable String id) {
        return weatherRepository.deleteById(id);
    }

    @GetMapping("/city/{city}")
    public Flux<WeatherDto> findByCity(@PathVariable String city) {
        return weatherRepository.findByCity(city);
    }
}
