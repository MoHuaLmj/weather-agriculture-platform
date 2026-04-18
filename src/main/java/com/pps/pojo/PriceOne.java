package com.pps.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceOne {
    private String cateName;
    private String breedName;
    private String unit;
    private Double nowAvgPrice;
    private String provinceName;
    private String cityName;
    private String areaName;
    private LocalDate marketDate;
}
