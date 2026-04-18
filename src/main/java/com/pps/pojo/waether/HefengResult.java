package com.pps.pojo.waether;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author 皮皮史
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HefengResult extends TemperatureInfo {
    private Integer code;
    private List<HefengInfo> daily;
}