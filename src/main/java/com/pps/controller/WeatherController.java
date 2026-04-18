package com.pps.controller;

import com.pps.pojo.Result;
import com.pps.pojo.waether.TemperatureInfo;
import com.pps.service.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * @author 皮皮史
 * @version 1.0
 */
@RestController
@RequestMapping("/weather")
@Slf4j
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping
    public Result getWeatherData(String regionCode,@DateTimeFormat(pattern = "mmmm-YY-dd") LocalDate date){
        log.info("查询天气信息: {} {}", regionCode, date);

        TemperatureInfo temperatureInfo = weatherService.select(regionCode, date);

        if(temperatureInfo == null){
            return Result.error("查询不到目标信息");
        }

        return Result.success(temperatureInfo);
    }

}
