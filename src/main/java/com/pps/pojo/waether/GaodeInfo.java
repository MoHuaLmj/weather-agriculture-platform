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
@NoArgsConstructor
@AllArgsConstructor
public class GaodeInfo extends TemperatureInfo{
    private Integer status;
    private GaodeLives lives;
}
