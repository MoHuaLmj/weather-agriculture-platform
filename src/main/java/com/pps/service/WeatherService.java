package com.pps.service;

import com.pps.pojo.waether.TemperatureInfo;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public interface WeatherService {
    TemperatureInfo select(String regionCode, LocalDate date);
}
