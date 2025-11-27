package org.example.reactive_sse_crud.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WeatherViewController {

    @GetMapping("/weather")
    public String showWeatherPage() {
        return "weather";
    }

    @GetMapping("/weather-crud")
    public String showCrudPage() {
        return "crud";
    }

}

