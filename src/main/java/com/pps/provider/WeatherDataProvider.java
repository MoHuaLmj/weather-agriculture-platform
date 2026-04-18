package com.pps.provider;

import com.pps.pojo.waether.TemperatureInfo;

import java.time.LocalDate;
import java.util.List;

public interface WeatherDataProvider {


    TemperatureInfo getTemperature(String regionCode, LocalDate date);
}
