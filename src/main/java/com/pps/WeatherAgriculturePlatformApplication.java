package com.pps;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WeatherAgriculturePlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherAgriculturePlatformApplication.class, args);
    }

}
