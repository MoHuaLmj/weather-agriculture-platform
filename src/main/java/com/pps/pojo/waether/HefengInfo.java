package com.pps.pojo.waether;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HefengInfo extends TemperatureInfo {
    private LocalDate fxDate;
    private LocalTime sunrise;
    private LocalTime sunset;
    private LocalTime moonrise;
    private LocalTime moonset;
    private String moonPhase;
    private Integer moonPhaseIcon;
    private Integer tempMax;
    private Integer tempMin;
    private String iconDay;
    private String textDay;
    private String iconNight;
    private String textNight;
    private String wind360Day;
    private String windDirDay;
    private String windScaleDay;
    private String windSpeedDay;
    private String wind360Night;
    private String windDirNight;
    private String windScaleNight;
    private String windSpeedNight;
    private Integer humidity;
    private Double precip;
    private Integer pressure;
    private Integer vis;
    private Integer cloud;
    private Integer uvIndex;

    private String location;
}
