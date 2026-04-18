package com.pps.controller;

import com.pps.pojo.PriceOne;
import com.pps.pojo.Result;
import com.pps.service.PriceService;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.C;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * @author 皮皮史
 * @version 1.0
 */
@RestController
@RequestMapping("/price")
@Slf4j
public class PriceController {

    @Autowired
    private PriceService priceService;

    @GetMapping
    public Result getPrice(String areaName, String categoryName, LocalDate date){
        log.info("查询价格信息: {} {} {}", areaName, categoryName, date);

        List<PriceOne> prices = priceService.getPrice(areaName, categoryName, date);
        return Result.success(prices);
    }
}
