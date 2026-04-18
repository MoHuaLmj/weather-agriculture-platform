package com.pps.pojo.waether;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 皮皮史
 * @version 1.0
 * 天气返回格式的父类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemperatureInfo {
    private Integer tempType;

}
