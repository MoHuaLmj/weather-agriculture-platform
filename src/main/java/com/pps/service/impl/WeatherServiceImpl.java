package com.pps.service.impl;

import com.pps.mapper.GaodeMapper;
import com.pps.mapper.HefengMapper;
import com.pps.pojo.waether.GaodeInfo;
import com.pps.pojo.waether.GaodeResult;
import com.pps.pojo.waether.HefengResult;
import com.pps.pojo.waether.TemperatureInfo;
import com.pps.provider.impl.GaodeProvider;
import com.pps.provider.impl.HefengProvider;
import com.pps.service.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.LocalDate;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Slf4j
@Service
public class WeatherServiceImpl implements WeatherService {

    @Autowired
    private GaodeProvider gaodeProvider;
    @Autowired
    private HefengProvider hefengProvider;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private HefengMapper hefengMapper;

    @Autowired
    private GaodeMapper gaodeMapper;


    /**
     * 查询某天某地区的天气
     * @param regionCode
     * @param date
     * @return
     */
    @Override
    public TemperatureInfo select(String regionCode, LocalDate date) {
        // 判断date是否符合要求 防止缓存击穿
        if (date.isBefore(LocalDate.now().minusDays(3)) ||
        date.isAfter(LocalDate.now().plusDays(7))){
            // -1 表示查询不到
            return null;
        }

        return hefengProvider.getTemperature(regionCode, date);
    }

    @Scheduled(cron = "0 0 2 * * *")
    private void fetchWeatherByFixedRate(){

        log.info("每天两点获取天气热点数据存入数据库");
        HefengResult result = restTemplate.getForObject(URI.create("https://nt38kqqfpp.re.qweatherapi.com/v7/weather/3d?location=" + "100010"), HefengResult.class);
        // 存入数据库
        hefengMapper.insert(result);

        GaodeResult gaodeResult = restTemplate.getForObject(URI.create("https://restapi.amap.com/v3/weather/weatherInfo?city=" + "101010100" + "&key=abcdefg"), GaodeResult.class);
        GaodeInfo info = new GaodeInfo(gaodeResult.getStatus(), gaodeResult.getLives().getFirst());
        info.setTempType(1);
        gaodeMapper.insert(info);
    }
}
