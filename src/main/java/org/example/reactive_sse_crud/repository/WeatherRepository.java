package org.example.reactive_sse_crud.repository;

import org.example.reactive_sse_crud.dto.WeatherDto;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface WeatherRepository extends ReactiveMongoRepository<WeatherDto, String> {
    Flux<WeatherDto> findByCity(String city);
}


