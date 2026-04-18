package com.pps.pojo;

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
public class PriceResult {
    private Integer code;
    private String msg;
    private String traceId;
    private List<PriceOne> data;
}
